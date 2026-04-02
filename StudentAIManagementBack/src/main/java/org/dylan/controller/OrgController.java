package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.Result;
import org.dylan.dto.response.OrgTreeResponse;
import org.dylan.service.SchoolService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrgController {

    private final SchoolService schoolService;

    @GetMapping("/tree")
    public Result<OrgTreeResponse> getOrgTree() {
        return Result.success(schoolService.getOrgTree());
    }
}
