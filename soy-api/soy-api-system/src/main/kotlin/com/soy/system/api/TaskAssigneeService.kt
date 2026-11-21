package com.soy.system.api

import com.soy.system.api.domain.TaskAssigneeDTO
import com.soy.system.api.model.TaskAssigneeBody

/**
 * 工作流设计器获取任务执行人
 */
interface TaskAssigneeService {
    /**
     * 查询角色并返回任务指派的列表，支持分页
     */
    fun selectRolesByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO

    /**
     * 查询岗位并返回任务指派的列表，支持分页
     */
    fun selectPostsByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO

    /**
     * 查询部门并返回任务指派的列表，支持分页
     */
    fun selectDeptsByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO

    /**
     * 查询用户并返回任务指派的列表，支持分页
     */
    fun selectUsersByTaskAssigneeList(taskQuery: TaskAssigneeBody): TaskAssigneeDTO
}
