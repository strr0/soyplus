package com.soy.common.core.utils

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.lang.tree.Tree
import cn.hutool.core.lang.tree.TreeNodeConfig
import cn.hutool.core.lang.tree.TreeUtil
import cn.hutool.core.lang.tree.parser.NodeParser
import cn.hutool.core.util.ReflectUtil
import cn.hutool.core.util.StrUtil

/**
 * 扩展 hutool TreeUtil 封装系统树构建
 */
object TreeBuildUtils {

    /**
     * 根据前端定制差异化字段（名称键调整为 label）。
     */
    @JvmField
    val DEFAULT_CONFIG: TreeNodeConfig = TreeNodeConfig.DEFAULT_CONFIG.setNameKey("label")

    /**
     * 使用动态规划构建树形结构。
     *
     * @param items      节点列表项
     * @param parentId   顶级父节点ID
     * @param classifier 父ID分类函数
     * @param action     回溯动作（通常为节点设置 children）
     * @return 顶级节点列表
     */
    @JvmStatic
    fun <K, T> build(
        items: List<T>,
        parentId: K,
        classifier: (T) -> K,
        action: (T, Map<K, List<T>>) -> Unit,
    ): List<T> {
        val nodeTreeMaps = items.groupBy(classifier)
        items.forEach { action(it, nodeTreeMaps) }
        return nodeTreeMaps[parentId] ?: emptyList()
    }

    /**
     * 构建树形结构（顶级父ID取自首个节点的 parentId）。
     */
    @JvmStatic
    fun <T, K> build(list: List<T>, nodeParser: NodeParser<T, K>): List<Tree<K>> {
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList()
        }
        @Suppress("UNCHECKED_CAST")
        val parentId = ReflectUtil.getFieldValue(list.first(), "parentId") as K
        return TreeUtil.build(list, parentId, DEFAULT_CONFIG, nodeParser)
    }

    /**
     * 构建树形结构（指定顶级父ID）。
     */
    @JvmStatic
    fun <T, K> build(list: List<T>, parentId: K, nodeParser: NodeParser<T, K>): List<Tree<K>> {
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList()
        }
        return TreeUtil.build(list, parentId, DEFAULT_CONFIG, nodeParser)
    }

    /**
     * 构建多根节点的树结构（支持多个顶级节点）。
     *
     * @param list        原始数据列表
     * @param getId       获取节点ID
     * @param getParentId 获取节点父级ID
     * @param parser      树节点属性映射器
     * @return 构建完成的树形结构（可能包含多个顶级根节点）
     */
    @JvmStatic
    fun <T, K> buildMultiRoot(
        list: List<T>,
        getId: (T) -> K,
        getParentId: (T) -> K,
        parser: NodeParser<T, K>,
    ): List<Tree<K>> {
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList()
        }
        val rootParentIds = list.map(getParentId).toMutableSet()
        rootParentIds.removeAll(list.map(getId).toSet())
        return rootParentIds.flatMap { rootParentId -> TreeUtil.build(list, rootParentId, parser) }
    }

    /**
     * 获取节点列表中所有节点的叶子节点。
     */
    @JvmStatic
    fun <K> getLeafNodes(nodes: List<Tree<K>>?): List<Tree<K>> {
        if (CollUtil.isEmpty(nodes)) {
            return CollUtil.newArrayList()
        }
        return nodes!!.flatMap { extractLeafNodes(it) }
    }

    /**
     * 构建树节点路径 Map：路径为 key，节点为 value（深度优先）。
     *
     * @param trees       树结构
     * @param joiner      拼接符 / - _
     * @param fieldGetter 路径拼接字段（如 Tree::getName）
     * @return Map<拼接路径, 原始Tree节点>
     */
    @JvmStatic
    fun <K> buildTreeNodeMap(
        trees: List<Tree<K>>,
        joiner: String,
        fieldGetter: (Tree<K>) -> CharSequence?,
    ): Map<String, Tree<K>> {
        val nodeMap = LinkedHashMap<String, Tree<K>>()
        doBuildTreeNodeMap(trees, "", joiner, fieldGetter, nodeMap)
        return nodeMap
    }

    /**
     * 获取指定节点下的所有叶子节点。
     */
    private fun <K> extractLeafNodes(node: Tree<K>): List<Tree<K>> {
        if (!node.hasChild()) {
            return listOf(node)
        }
        return node.children.flatMap { extractLeafNodes(it) }
    }

    /**
     * 递归构建【路径为key，节点为value】的Map。
     */
    private fun <K> doBuildTreeNodeMap(
        trees: List<Tree<K>>?,
        parentPath: String,
        joiner: String,
        fieldGetter: (Tree<K>) -> CharSequence?,
        nodeMap: LinkedHashMap<String, Tree<K>>,
    ) {
        if (CollUtil.isEmpty(trees)) {
            return
        }
        for (tree in trees!!) {
            val field = fieldGetter(tree)
            if (StrUtil.isEmpty(field)) {
                continue
            }
            val currentPath = if (StrUtil.isEmpty(parentPath)) field.toString() else parentPath + joiner + field
            nodeMap[currentPath] = tree
            doBuildTreeNodeMap(tree.children, currentPath, joiner, fieldGetter, nodeMap)
        }
    }
}