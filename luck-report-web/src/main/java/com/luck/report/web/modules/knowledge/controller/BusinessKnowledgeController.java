package com.luck.report.web.modules.knowledge.controller;

import com.luck.report.core.exception.ReportBizException;
import com.luck.report.web.common.domain.vo.PageResultVO;
import com.luck.report.web.common.domain.vo.ResultVO;
import com.luck.report.web.locale.ReportI18n;
import com.luck.report.web.modules.knowledge.domain.dto.BusinessKnowledgeQueryDTO;
import com.luck.report.web.modules.knowledge.domain.dto.CreateBusinessKnowledgeDTO;
import javax.validation.Valid;

import com.luck.report.web.modules.knowledge.domain.dto.UpdateBusinessKnowledgeDTO;
import com.luck.report.web.modules.knowledge.domain.dto.UpdateKnowledgeChunkDTO;
import com.luck.report.web.modules.knowledge.domain.vo.BusinessKnowledgeVO;
import com.luck.report.web.modules.knowledge.domain.vo.KnowledgeChunkVO;
import com.luck.report.web.modules.knowledge.service.BusinessKnowledgeService;
import com.luck.report.web.common.utils.ResultVOUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 业务知识管理Controller
 *
 * @author luck
 */
@Slf4j
@RestController("bean.businessKnowledgeController")
@RequestMapping("${luck-report.servletPrefix:}/business_knowledge")
@AllArgsConstructor
public class BusinessKnowledgeController {

    @Qualifier("bean.businessKnowledgeService")
    private final BusinessKnowledgeService businessKnowledgeService;

    @GetMapping("/get/{id}")
    public ResultVO<BusinessKnowledgeVO> getById(@PathVariable("id") String id) {
        BusinessKnowledgeVO knowledge = businessKnowledgeService.getById(id);
        return ResultVOUtils.success("success.knowledge.bizDetailLoaded", knowledge);
    }

    @PostMapping(value = "/create")
    public ResultVO<String> create(
            @RequestParam("title") String title,
            @RequestParam("type") String type,
            @RequestParam(value = "question", required = false) String question,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "splitterType", required = false) String splitterType,
            @RequestParam("modelId") String modelId) {

        CreateBusinessKnowledgeDTO dto = new CreateBusinessKnowledgeDTO();
        dto.setTitle(title);
        dto.setType(type);
        dto.setQuestion(question);
        dto.setContent(content);
        dto.setFile(file);
        dto.setSplitterType(splitterType);
        dto.setModelId(modelId);

        try {
            BusinessKnowledgeVO knowledge = businessKnowledgeService.create(dto);
            return ResultVOUtils.success("success.knowledge.bizCreated", knowledge.getId());
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @PutMapping("/update/{id}")
    public ResultVO<Boolean> update(@PathVariable("id") String id,
                                    @RequestBody UpdateBusinessKnowledgeDTO updateDTO) {
        try {
            businessKnowledgeService.update(id, updateDTO);
            return ResultVOUtils.success("success.knowledge.bizUpdated", true);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @PostMapping("/enable/{id}")
    public ResultVO<Boolean> updateEnabledStatus(@PathVariable("id") String id,
                                                 @RequestParam(value = "enabled") Boolean enabled) {
        try {
            businessKnowledgeService.updateEnabledStatus(id, enabled);
            return ResultVOUtils.success("success.knowledge.bizStatusUpdated", true);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResultVO<Boolean> removeById(@PathVariable("id") String id) {
        try {
            boolean result = businessKnowledgeService.removeById(id);
            return result ? ResultVOUtils.success("success.knowledge.bizDeleted", true)
                    : ResultVOUtils.<Boolean>error("error.knowledge.bizDeleteFailed");
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @DeleteMapping("/batch/delete")
    public ResultVO<Boolean> removeByIds(@RequestBody List<String> ids) {
        try {
            businessKnowledgeService.removeByIds(ids);
            return ResultVOUtils.success("success.knowledge.bizDeleted", true);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @PostMapping("/page")
    public PageResultVO<BusinessKnowledgeVO> listPage(@Valid @RequestBody BusinessKnowledgeQueryDTO queryDTO) {
        return businessKnowledgeService.listPage(queryDTO);
    }

    @PostMapping("/retry_embedding/{id}")
    public ResultVO<Boolean> retryEmbedding(@PathVariable("id") String id) {
        try {
            businessKnowledgeService.retryEmbedding(id);
            return ResultVOUtils.success("success.knowledge.bizRetried", true);
        } catch (ReportBizException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @GetMapping("/{id}/chunks/list")
    public ResultVO<List<KnowledgeChunkVO>> listChunks(@PathVariable("id") String id) {
        return ResultVOUtils.success("success.knowledge.bizDetailLoaded",
                businessKnowledgeService.listChunks(id));
    }

    @PutMapping("/{id}/chunks/update/{vectorId}")
    public ResultVO<Boolean> updateChunk(@PathVariable("id") String id,
                                         @PathVariable("vectorId") String vectorId,
                                         @Valid @RequestBody UpdateKnowledgeChunkDTO dto) {
        try {
            businessKnowledgeService.updateChunk(id, vectorId, dto);
            return ResultVOUtils.success("success.knowledge.bizUpdated", true);
        } catch (ReportBizException | IllegalArgumentException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    @DeleteMapping("/{id}/chunks/delete/{vectorId}")
    public ResultVO<Boolean> removeChunk(@PathVariable("id") String id,
                                         @PathVariable("vectorId") String vectorId) {
        try {
            businessKnowledgeService.removeChunk(id, vectorId);
            return ResultVOUtils.success("success.knowledge.bizDeleted", true);
        } catch (ReportBizException | IllegalArgumentException e) {
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

}
