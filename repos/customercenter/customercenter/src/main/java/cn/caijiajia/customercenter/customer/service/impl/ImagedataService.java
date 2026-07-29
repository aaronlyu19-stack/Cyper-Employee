package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.resp.customer.CustomerImageDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.IdcardImageResp;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 图片服务
 *
 * @author 付晓飞
 * @date 2024/11/8 09:54
 */
@Slf4j
@Service
public class ImagedataService {

    @Resource
    private ImagedataFeignClient imagedataFeignClient;

    @Resource(name = "taskExecutorForQueryImage")
    private ThreadPoolTaskExecutor taskExecutorForQueryImage;

    /**
     * 证件影响使用最新数据
     * @param mainDto       客户主信息
     */
    public void handleIdCard(CustomerMainDto mainDto) {
        // 超时重试优化
        try {
            Future<IdcardImageResp> submitResult = taskExecutorForQueryImage.submit(() -> imagedataFeignClient.getLastIdCardPhoto(mainDto.getUid()));
            IdcardImageResp idcardImageResp = submitResult.get(1, TimeUnit.SECONDS);
            if (idcardImageResp != null) {
                mainDto.setCertificateFrontId(idcardImageResp.getIdcardFront());
                mainDto.setCertificateBackId(idcardImageResp.getIdcardBack());
            }
        } catch (Exception e) {
            log.info("查询imagedata失败", e);
            IdcardImageResp lastIdCardPhoto = imagedataFeignClient.getLastIdCardPhoto(mainDto.getUid());
            if (lastIdCardPhoto != null) {
                mainDto.setCertificateFrontId(lastIdCardPhoto.getIdcardFront());
                mainDto.setCertificateBackId(lastIdCardPhoto.getIdcardBack());
            }
            log.info("查询imagedata重试结束！");
        }
    }


    /**
     * 查询客户图片信息
     *
     * @param customer 客户主要信息对象，用于获取客户UID等信息
     * @param queryScore 是否查询图片评分信息
     * @param queryBase64 是否查询图片Base64编码数据
     * @return 客户图片信息列表，包含图片的基本信息和Base64数据（如果请求的话）
     */
    public List<CustomerImageDto> queryCustomerImageInfo(CustomerMainInfo customer, boolean queryScore, boolean queryBase64) {
        // customer 不为空
        if (customer == null || customer.getCertificateFrontId() == null || customer.getCertificateBackId() == null) {
            return new ArrayList<>();
        }
        // 构建通用查询图片信息请求参数
        GeneralQueryImgInfo queryImgInfo = GeneralQueryImgInfo.builder()
                .uid(customer.getUid())
                .imgIdList(Lists.newArrayList(customer.getCertificateFrontId(), customer.getCertificateBackId()))
                .queryScore(queryScore)
                .bizImgType("idcard")
                .queryBase64(queryBase64)
                .build();

        // 调用远程服务查询图片信息
        List<QueryImageInfoResp> queryImageInfoResps = imagedataFeignClient.generalQueryImgInfo(queryImgInfo);

        // 将响应结果转换为CustomerImageDto对象列表
        return Optional.ofNullable(queryImageInfoResps).orElse(new ArrayList<>()).stream()
                .map(resp -> {
                    CustomerImageDto dto = CustomerImageDto.builder().build();
                    BeanUtil.copyProperties(resp, dto);
                    return dto;
                })
                .collect(Collectors.toList());
       }

}
