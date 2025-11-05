package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.plant.common.BusinessException;
import com.plant.entity.GrowthAlbum;
import com.plant.mapper.GrowthAlbumMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class GrowthAlbumService {
    
    @Autowired
    private GrowthAlbumMapper growthAlbumMapper;
    
    @Autowired
    private OssService ossService;
    
    @Autowired
    private com.plant.utils.ServiceHelper serviceHelper;
    
    @Autowired
    private com.plant.utils.CacheHelper cacheHelper;
    
    @Transactional(rollbackFor = Exception.class)
    public GrowthAlbum uploadPhoto(Long userId, Long userPlantId, MultipartFile file, String remarks) {
        // 验证用户植物
        serviceHelper.validateUserPlantOwnership(userPlantId, userId);
        
        // 上传到OSS
        String folder = String.format("plant-album/%s/%s", userId, userPlantId);
        String photoUrl = ossService.uploadFile(file, folder);
        
        // 保存到数据库
        GrowthAlbum album = new GrowthAlbum();
        album.setUserPlantId(userPlantId);
        album.setPhotoUrl(photoUrl);
        album.setUploadTime(LocalDateTime.now());
        album.setRemarks(remarks);
        album.setCreateTime(LocalDateTime.now());
        
        growthAlbumMapper.insert(album);
        
        // 清除相关缓存
        cacheHelper.clearUserStatistics(userId);
        
        return album;
    }
    
    public List<GrowthAlbum> getAlbumList(Long userId, Long userPlantId) {
        LambdaQueryWrapper<GrowthAlbum> wrapper = new LambdaQueryWrapper<>();
        
        if (userPlantId != null) {
            // 验证用户植物
            serviceHelper.validateUserPlantOwnership(userPlantId, userId, "无权查看此植物的相册");
            wrapper.eq(GrowthAlbum::getUserPlantId, userPlantId);
        } else {
            // 查询该用户所有植物的相册
            List<Long> plantIds = serviceHelper.getUserPlantIds(userId);
            if (plantIds.isEmpty()) {
                return List.of();
            }
            wrapper.in(GrowthAlbum::getUserPlantId, plantIds);
        }
        
        wrapper.orderByDesc(GrowthAlbum::getUploadTime);
        return growthAlbumMapper.selectList(wrapper);
    }
    
    public void deletePhoto(Long userId, Long id) {
        GrowthAlbum album = growthAlbumMapper.selectById(id);
        if (album == null) {
            throw new BusinessException("照片不存在");
        }
        
        // 验证权限
        serviceHelper.validateUserPlantOwnership(album.getUserPlantId(), userId, "无权删除此照片");
        
        // 删除OSS文件
        ossService.deleteFile(album.getPhotoUrl());
        
        // 删除数据库记录
        growthAlbumMapper.deleteById(id);
        
        // 清除相关缓存
        cacheHelper.clearUserStatistics(userId);
    }
}

