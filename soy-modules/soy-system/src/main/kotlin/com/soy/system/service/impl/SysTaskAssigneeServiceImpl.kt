package com.soy.system.service.impl

import cn.hutool.core.convert.Convert
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.api.TaskAssigneeService
import com.soy.system.api.domain.TaskAssigneeDTO
import com.soy.system.api.model.TaskAssigneeBody
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.bo.SysPostBo
import com.soy.system.domain.bo.SysRoleBo
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.SysDeptVo
import com.soy.system.domain.vo.SysPostVo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysPostService
import com.soy.system.service.ISysRoleService
import com.soy.system.service.ISysUserService

/**
 * 工作流设计器获取任务执行人
 */
class SysTaskAssigneeServiceImpl(
    // 上级Service注入下级Service 其他Service永远不可能注入当前类 避免循环注入
    private val postService: ISysPostService,
    private val deptService: ISysDeptService,
    private val userService: ISysUserService,
    private val roleService: ISysRoleService,
) : TaskAssigneeService {

    /**
     * 查询角色并返回任务指派的列表，支持分页
     */
    override fun selectRolesByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO {
        val pageQuery: PageQuery = PageQuery(taskQuery.pageSize, taskQuery.pageNum)
        val bo: SysRoleBo = SysRoleBo()
        bo.roleKey = taskQuery.handlerCode
        bo.roleName = taskQuery.handlerName
        bo.status = SystemConstants.NORMAL
        bo.beginTime = taskQuery.beginTime
        bo.endTime = taskQuery.endTime
        val page: PageResult<SysRoleVo> = roleService.selectPageRoleList(bo, pageQuery)
        // 使用封装的字段映射方法进行转换
        val handlers: List<TaskAssigneeDTO.TaskHandler>? = TaskAssigneeDTO.convertToHandlerList(
            page.rows,
            { item -> Convert.toStr(item.roleId) },
            SysRoleVo::roleKey,
            SysRoleVo::roleName,
            { item -> "" },
            SysRoleVo::createTime
        )
        return TaskAssigneeDTO(page.total, handlers)
    }

    /**
     * 查询岗位并返回任务指派的列表，支持分页
     */
    override fun selectPostsByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO {
        val pageQuery: PageQuery = PageQuery(taskQuery.pageSize, taskQuery.pageNum)
        val bo: SysPostBo = SysPostBo()
        bo.postCategory = taskQuery.handlerCode
        bo.postName = taskQuery.handlerName
        bo.status = SystemConstants.NORMAL
        bo.beginTime = taskQuery.beginTime
        bo.endTime = taskQuery.endTime
        bo.belongDeptId = Convert.toLong(taskQuery.groupId)
        val page: PageResult<SysPostVo> = postService.selectPagePostList(bo, pageQuery)
        // 使用封装的字段映射方法进行转换
        val handlers: List<TaskAssigneeDTO.TaskHandler>? = TaskAssigneeDTO.convertToHandlerList(
            page.rows,
            { item -> Convert.toStr(item.postId) },
            SysPostVo::postCategory,
            SysPostVo::postName,
            { item -> Convert.toStr(item.deptId) },
            SysPostVo::createTime
        )
        return TaskAssigneeDTO(page.total, handlers)
    }

    /**
     * 查询部门并返回任务指派的列表，支持分页
     */
    override fun selectDeptsByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO {
        val pageQuery: PageQuery = PageQuery(taskQuery.pageSize, taskQuery.pageNum)
        val bo: SysDeptBo = SysDeptBo()
        bo.deptCategory = taskQuery.handlerCode
        bo.deptName = taskQuery.handlerName
        bo.status = SystemConstants.NORMAL
        bo.beginTime = taskQuery.beginTime
        bo.endTime = taskQuery.endTime
        bo.belongDeptId = Convert.toLong(taskQuery.groupId)
        val page: PageResult<SysDeptVo> = deptService.selectPageDeptList(bo, pageQuery)
        // 使用封装的字段映射方法进行转换
        val handlers: List<TaskAssigneeDTO.TaskHandler>? = TaskAssigneeDTO.convertToHandlerList(
            page.rows,
            { item -> Convert.toStr(item.deptId) },
            SysDeptVo::deptCategory,
            SysDeptVo::deptName,
            { item -> Convert.toStr(item.parentId) },
            SysDeptVo::createTime
        )
        return TaskAssigneeDTO(page.total, handlers)
    }

    /**
     * 查询用户并返回任务指派的列表，支持分页
     */
    override fun selectUsersByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO {
        val pageQuery: PageQuery = PageQuery(taskQuery.pageSize, taskQuery.pageNum)
        val bo: SysUserBo = SysUserBo()
        bo.userName = taskQuery.handlerCode
        bo.nickName = taskQuery.handlerName
        bo.status = SystemConstants.NORMAL
        bo.beginTime = taskQuery.beginTime
        bo.endTime = taskQuery.endTime
        bo.deptId = Convert.toLong(taskQuery.groupId)
        val page: PageResult<SysUserVo> = userService.selectPageUserList(bo, pageQuery)
        // 使用封装的字段映射方法进行转换
        val handlers: List<TaskAssigneeDTO.TaskHandler>? = TaskAssigneeDTO.convertToHandlerList(
            page.rows,
            { item -> Convert.toStr(item.userId) },
            SysUserVo::userName,
            SysUserVo::nickName,
            { item -> Convert.toStr(item.deptId) },
            SysUserVo::createTime
        )
        return TaskAssigneeDTO(page.total, handlers)
    }
}
