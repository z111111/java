package com.xifeng.fxh.controller;

import com.xifeng.fxh.common.Result;
import com.xifeng.fxh.mapper.BannerMapper;
import com.xifeng.fxh.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fxh/v1/banners")
public class BannerController {
    private final BannerMapper bannerMapper;

    @GetMapping
    public Result<List<BannerVO>> list() {
        return Result.ok(bannerMapper.selectVisible());
    }
}
