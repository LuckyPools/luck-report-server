package com.luck.report.web.modules.agentrule.controller;

import com.luck.report.core.exception.ReportBizException;
import com.luck.report.web.common.domain.vo.PageResultVO;
import com.luck.report.web.common.domain.vo.ResultVO;
import com.luck.report.web.locale.ReportI18n;
import com.luck.report.web.modules.agentrule.domain.dto.AgentRuleDTO;
import com.luck.report.web.modules.agentrule.domain.dto.AgentRuleQueryDTO;
import com.luck.report.web.modules.agentrule.domain.vo.AgentRulePromptVO;
import com.luck.report.web.modules.agentrule.service.AgentRuleService;
import com.luck.report.web.common.utils.ResultVOUtils;
import javax.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 智能体规则管理 Controller
 *
 * @author luck
 */
@AllArgsConstructor
@RestController("bean.agentRuleController")
@RequestMapping("${luck-report.servletPrefix:}/agent_rule")
public class AgentRuleController {

    @Qualifier("bean.agentRuleService")
    private final AgentRuleService agentRuleService;

    /**
     * 拼接已启用规则，供 Agent/Harness 对话前注入
     *
     * @return 拼接后的提示词
     */
    @GetMapping("/prompt")
    public ResultVO<AgentRulePromptVO> prompt() {
        try {
            return ResultVOUtils.success("success.agentRule.promptLoaded", agentRuleService.buildPrompt());
        } catch (ReportBizException e) {
            return ResultVOUtils.error("error.agentRule.promptFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 根据ID查询规则详情
     *
     * @param id 规则ID
     * @return 规则详情
     */
    @GetMapping("/get/{id}")
    public ResultVO<AgentRuleDTO> getById(@PathVariable("id") String id) {
        AgentRuleDTO rule = agentRuleService.getById(id);
        return ResultVOUtils.success("success.agentRule.detailLoaded", rule);
    }

    /**
     * 创建规则
     *
     * @param dto 规则 DTO
     * @return 新建规则ID
     */
    @PostMapping("/create")
    public ResultVO<String> create(@Valid @RequestBody AgentRuleDTO dto) {
        try {
            AgentRuleDTO created = agentRuleService.create(dto);
            return ResultVOUtils.success("success.agentRule.saved", created.getId());
        } catch (ReportBizException e) {
            return ResultVOUtils.error("error.agentRule.saveFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 更新规则
     *
     * @param id 规则ID
     * @param dto 规则 DTO
     * @return 操作结果
     */
    @PutMapping("/update/{id}")
    public ResultVO<Boolean> update(@PathVariable("id") String id,
                                    @Valid @RequestBody AgentRuleDTO dto) {
        try {
            agentRuleService.update(id, dto);
            return ResultVOUtils.success("success.agentRule.updated", true);
        } catch (ReportBizException e) {
            return ResultVOUtils.error("error.agentRule.updateFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 启用或停用规则
     *
     * @param id 规则ID
     * @param enabled 是否生效
     * @return 操作结果
     */
    @PostMapping("/enable/{id}")
    public ResultVO<Boolean> updateEnabledStatus(@PathVariable("id") String id,
                                                 @RequestParam("enabled") Boolean enabled) {
        try {
            agentRuleService.updateEnabledStatus(id, enabled);
            String key = Boolean.TRUE.equals(enabled) ? "success.agentRule.enabled" : "success.agentRule.disabled";
            return ResultVOUtils.success(key, true);
        } catch (ReportBizException e) {
            return ResultVOUtils.error(
                    Boolean.TRUE.equals(enabled) ? "error.agentRule.enableFailed" : "error.agentRule.disableFailed",
                    ReportI18n.messageOf(e));
        }
    }

    /**
     * 删除规则
     *
     * @param id 规则ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public ResultVO<Boolean> removeById(@PathVariable("id") String id) {
        try {
            boolean result = agentRuleService.removeById(id);
            return result ? ResultVOUtils.success("success.agentRule.deleted", true)
                    : ResultVOUtils.<Boolean>error("error.agentRule.deleteFailed");
        } catch (ReportBizException e) {
            return ResultVOUtils.error("error.agentRule.deleteFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 批量删除规则
     *
     * @param ids 规则ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch/delete")
    public ResultVO<Boolean> removeByIds(@RequestBody List<String> ids) {
        try {
            agentRuleService.removeByIds(ids);
            return ResultVOUtils.success("success.agentRule.deleted", true);
        } catch (ReportBizException e) {
            return ResultVOUtils.error("error.agentRule.deleteFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 分页查询规则列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @PostMapping("/page")
    public PageResultVO<AgentRuleDTO> listPage(@Valid @RequestBody AgentRuleQueryDTO queryDTO) {
        return agentRuleService.listPage(queryDTO);
    }
}
