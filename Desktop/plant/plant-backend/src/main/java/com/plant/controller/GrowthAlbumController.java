package com.plant.controller;

import com.plant.common.Result;
import com.plant.entity.GrowthAlbum;
import com.plant.service.GrowthAlbumService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/album")
public class GrowthAlbumController {
    
    @Autowired
    private GrowthAlbumService growthAlbumService;
    
    @PostMapping("/upload")
    public Result<GrowthAlbum> uploadPhoto(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userPlantId") Long userPlantId,
            @RequestParam(required = false) String remarks,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        GrowthAlbum album = growthAlbumService.uploadPhoto(userId, userPlantId, file, remarks);
        return Result.success("上传成功", album);
    }
    
    @GetMapping("/list")
    public Result<List<GrowthAlbum>> getAlbumList(
            @RequestParam(required = false) Long userPlantId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<GrowthAlbum> albums = growthAlbumService.getAlbumList(userId, userPlantId);
        return Result.success(albums);
    }
    
    @DeleteMapping("/delete/{id}")
    public Result<?> deletePhoto(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        growthAlbumService.deletePhoto(userId, id);
        return Result.success("删除成功");
    }
}

