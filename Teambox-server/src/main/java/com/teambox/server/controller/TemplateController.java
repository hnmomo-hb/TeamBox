package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.TemplateCreateRequest;
import com.teambox.server.entity.DocTemplate;
import com.teambox.server.service.TemplateService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {
    private final TemplateService templateService;
    private final CurrentUserUtil currentUserUtil;

    public TemplateController(TemplateService templateService, CurrentUserUtil currentUserUtil) {
        this.templateService = templateService; this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/public")
    public Result<List<DocTemplate>> getPublic(@RequestParam(required = false) String type,
                                               @RequestParam(required = false) String category,
                                               @RequestParam(defaultValue = "hot") String sort) {
        return Result.success(templateService.getPublicTemplates(type, category, sort));
    }

    @GetMapping("/space/{spaceId}")
    public Result<List<DocTemplate>> getSpace(@PathVariable Long spaceId,
                                              @RequestParam(required = false) String type,
                                              @RequestParam(required = false) String category) {
        return Result.success(templateService.getSpaceTemplates(spaceId, type, category));
    }

    @GetMapping("/{id}")
    public Result<DocTemplate> getById(@PathVariable Long id) {
        DocTemplate t = templateService.getById(id);
        return t != null ? Result.success(t) : Result.error(404, "模板不存在");
    }

    @PostMapping
    public Result<DocTemplate> create(@RequestBody TemplateCreateRequest req) {
        return Result.success(templateService.createTemplate(currentUserUtil.getCurrentUserId(), req));
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) { templateService.deleteTemplate(id); return Result.success("ok"); }

    @PostMapping("/{id}/use")
    public Result<Map<String,Object>> use(@PathVariable Long id, @RequestBody Map<String,Long> body) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(templateService.useTemplate(id, body.get("spaceId"), body.get("parentId"), userId));
    }

    @PostMapping("/resources/{id}/save-as-template")
    public Result<DocTemplate> saveAsTemplate(@PathVariable Long id, @RequestBody Map<String,String> body) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(templateService.saveAsTemplate(userId, id,
            body.get("name"), body.get("description"), body.get("category")));
    }
}
