package com.xifeng.fxh.controller;

import com.xifeng.fxh.common.Result;
import com.xifeng.fxh.service.ChannelActivityService;
import com.xifeng.fxh.vo.ChannelActivityPageVO;
import com.xifeng.fxh.vo.ChannelActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fxh/v1/channel-activities")
public class ChannelActivityController {
    private final ChannelActivityService service;

    @GetMapping
    public Result<ChannelActivityPageVO> list(@RequestParam(defaultValue = "all") String type,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(service.list(type, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<ChannelActivityVO> detail(@PathVariable Long id) {
        return Result.ok(service.detail(id));
    }
}
