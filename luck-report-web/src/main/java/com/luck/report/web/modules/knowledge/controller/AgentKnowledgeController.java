package com.luck.report.web.modules.knowledge.controller;

import com.luck.report.core.exception.ReportBizException;
import com.luck.report.web.common.domain.vo.PageResultVO;
import com.luck.report.web.common.domain.vo.ResultVO;
import com.luck.report.web.locale.ReportI18n;
import com.luck.report.web.modules.knowledge.domain.dto.AgentKnowledgeQueryDTO;
import com.luck.report.web.modules.knowledge.domain.dto.CreateAgentKnowledgeDTO;
import javax.validation.Valid;

import com.luck.report.web.modules.knowledge.domain.dto.UpdateAgentKnowledgeDTO;
import com.luck.report.web.modules.knowledge.domain.dto.UpdateKnowledgeChunkDTO;
import com.luck.report.web.modules.knowledge.domain.vo.AgentKnowledgeVO;
import com.luck.report.web.modules.knowledge.domain.vo.KnowledgeChunkVO;
import com.luck.report.web.modules.knowledge.service.AgentKnowledgeService;
import com.luck.report.web.common.utils.ResultVOUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 智能体知识管理Controller
 *
 * @author luck
 */
@Slf4j
@RestController("bean.agentKnowledgeController")
@RequestMapping("${luck-report.servletPrefix:}/agent_knowledge")
@AllArgsConstructor
public class AgentKnowledgeController {

    @Qualifier("bean.agentKnowledgeService")
    private final AgentKnowledgeService agentKnowledgeService;

    /**
     * 根据ID查询智能体知识详情
     *
     * @param id 智能体知识ID
     * @return 智能体知识详情
     */
    @GetMapping("/get/{id}")
    public ResultVO<AgentKnowledgeVO> getById(@PathVariable("id") String id) {
        AgentKnowledgeVO knowledge = agentKnowledgeService.getById(id);
        return ResultVOUtils.success("success.knowledge.agentDetailLoaded", knowledge);
    }

    /**
     * 创建智能体知识，支持文件上传
     *
     * @param title 知识标题
     * @param type 知识类型（DOCUMENT/QA/FAQ）
     * @param question 问题（QA/FAQ类型时使用）
     * @param content 内容（QA/FAQ类型时使用）
     * @param file 上传的文件（DOCUMENT类型时使用）
     * @param splitterType 分块策略类型
     * @return 创建的智能体知识
     */
    @PostMapping(value = "/create")
    public ResultVO<AgentKnowledgeVO> create(
            @RequestParam("title") String title,
            @RequestParam("type") String type,
            @RequestParam(value = "question", required = false) String question,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "splitterType", required = false) String splitterType,
            @RequestParam("modelId") String modelId) {

        CreateAgentKnowledgeDTO dto = new CreateAgentKnowledgeDTO();
        dto.setTitle(title);
        dto.setType(type);
        dto.setQuestion(question);
        dto.setContent(content);
        dto.setFile(file);
        dto.setSplitterType(splitterType);
        dto.setModelId(modelId);

        try {
            AgentKnowledgeVO knowledge = agentKnowledgeService.create(dto);
            return ResultVOUtils.success("success.knowledge.agentCreated", knowledge);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    /**
     * 更新智能体知识
     *
     * @param id 智能体知识ID
     * @param updateDTO 更新智能体知识DTO
     * @return 更新的智能体知识
     */
    @PutMapping("/update/{id}")
    public ResultVO<AgentKnowledgeVO> update(@PathVariable("id") String id, @RequestBody UpdateAgentKnowledgeDTO updateDTO) {
        try {
            AgentKnowledgeVO knowledge = agentKnowledgeService.update(id, updateDTO);
            return ResultVOUtils.success("success.knowledge.agentUpdated", knowledge);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    /**
     * 更新是否生效
     *
     * @param id 智能体知识ID
     * @param enabled 是否生效
     * @return 更新的智能体知识
     */
    @PostMapping("/enable/{id}")
    public ResultVO<AgentKnowledgeVO> updateEnabledStatus(@PathVariable("id") String id, @RequestParam(value = "enabled") Boolean enabled) {
        try {
            AgentKnowledgeVO knowledge = agentKnowledgeService.updateEnabledStatus(id, enabled);
            return ResultVOUtils.success("success.knowledge.agentUpdated", knowledge);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    /**
     * 删除智能体知识
     *
     * @param id 智能体知识ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public ResultVO<Boolean> removeById(@PathVariable("id") String id) {
        try {
            boolean result = agentKnowledgeService.removeById(id);
            return result ? ResultVOUtils.success("success.knowledge.agentDeleted", true)
                    : ResultVOUtils.<Boolean>error("error.knowledge.agentDeleteFailed");
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @DeleteMapping("/batch/delete")
    public ResultVO<Boolean> removeByIds(@RequestBody List<String> ids) {
        try {
            agentKnowledgeService.removeByIds(ids);
            return ResultVOUtils.success("success.knowledge.agentDeleted", true);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    /**
     * 分页查询智能体知识列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @PostMapping("/page")
    public PageResultVO<AgentKnowledgeVO> listPage(@Valid @RequestBody AgentKnowledgeQueryDTO queryDTO) {
        return agentKnowledgeService.listPage(queryDTO);
    }

    /**
     * 重试向量化
     *
     * @param id 智能体知识ID
     * @return 重试结果
     */
    @PostMapping("/retry_embedding/{id}")
    public ResultVO<Boolean> retryEmbedding(@PathVariable("id") String id) {
        try {
            agentKnowledgeService.retryEmbedding(id);
            return ResultVOUtils.success("success.knowledge.agentRetried", true);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @GetMapping("/{id}/chunks/list")
    public ResultVO<List<KnowledgeChunkVO>> listChunks(@PathVariable("id") String id) {
        return ResultVOUtils.success("success.knowledge.agentDetailLoaded",
                agentKnowledgeService.listChunks(id));
    }

    @PutMapping("/{id}/chunks/update/{vectorId}")
    public ResultVO<KnowledgeChunkVO> updateChunk(@PathVariable("id") String id,
                                                  @PathVariable("vectorId") String vectorId,
                                                  @Valid @RequestBody UpdateKnowledgeChunkDTO dto) {
        try {
            return ResultVOUtils.success("success.knowledge.agentUpdated",
                    agentKnowledgeService.updateChunk(id, vectorId, dto));
        } catch (ReportBizException | IllegalArgumentException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @DeleteMapping("/{id}/chunks/delete/{vectorId}")
    public ResultVO<Void> removeChunk(@PathVariable("id") String id,
                                      @PathVariable("vectorId") String vectorId) {
        try {
            agentKnowledgeService.removeChunk(id, vectorId);
            return ResultVOUtils.success("success.knowledge.agentDeleted", null);
        } catch (ReportBizException | IllegalArgumentException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

}
