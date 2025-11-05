package com.plant.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.plant.common.BusinessException;
import com.plant.config.AliyunOssProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
public class OssService {
    
    @Autowired
    private AliyunOssProperties ossProperties;
    
    public String uploadFile(MultipartFile file, String folder) {
        // 校验文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("请上传图片文件");
        }
        
        if (file.getSize() > 5 * 1024 * 1024) { // 5MB限制
            throw new BusinessException("图片大小不能超过5MB");
        }
        
        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = folder + "/" + UUID.randomUUID().toString() + extension;
        
        // 上传到OSS
        OSS ossClient = new OSSClientBuilder().build(
            ossProperties.getEndpoint(), 
            ossProperties.getAccessKeyId(), 
            ossProperties.getAccessKeySecret()
        );
        try {
            InputStream inputStream = file.getInputStream();
            
            // 设置对象元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(file.getSize());
            
            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                ossProperties.getBucketName(), 
                fileName, 
                inputStream,
                metadata
            );
            
            // 上传文件
            ossClient.putObject(putObjectRequest);
            
            // 上传后设置对象ACL为公共读，允许外部访问
            ossClient.setObjectAcl(ossProperties.getBucketName(), fileName, CannedAccessControlList.PublicRead);
            
            // 生成访问URL（公共读权限，可以直接访问）
            String url = String.format("https://%s.%s/%s", 
                ossProperties.getBucketName(), 
                ossProperties.getEndpoint().replace("https://", "").replace("http://", ""), 
                fileName);
            
            log.info("OSS文件上传成功，URL: {}", url);
            return url;
        } catch (Exception e) {
            log.error("OSS上传失败", e);
            throw new BusinessException("文件上传失败：" + e.getMessage());
        } finally {
            ossClient.shutdown();
        }
    }
    
    public void deleteFile(String url) {
        if (url == null || !url.contains(ossProperties.getBucketName())) {
            return;
        }
        
        try {
            String fileName = url.substring(
                url.indexOf(ossProperties.getBucketName()) + ossProperties.getBucketName().length() + 1
            );
            OSS ossClient = new OSSClientBuilder().build(
                ossProperties.getEndpoint(), 
                ossProperties.getAccessKeyId(), 
                ossProperties.getAccessKeySecret()
            );
            ossClient.deleteObject(ossProperties.getBucketName(), fileName);
            ossClient.shutdown();
        } catch (Exception e) {
            log.error("OSS删除失败", e);
        }
    }
}

