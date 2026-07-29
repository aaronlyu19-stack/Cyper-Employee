package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.req.ResignLocationInfoInsertReq;
import cn.caijiajia.hbloandeal.domain.UserLocationInfo;
import cn.caijiajia.hbloandeal.mapper.UserLocationInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * user_location_info表相关的操作
 *
 * @author hh～～
 * @date 2022/7/7 3:31 PM
 */
@Service
public class UserLocationInfoService {

    @Autowired
    private UserLocationInfoMapper userLocationInfoMapper;

    /**
     * 插入居住地信息
     *
     * @param resignLocationInfoInsertReq
     */
    public void insertUserLocationInfo(ResignLocationInfoInsertReq resignLocationInfoInsertReq) {

        UserLocationInfo userLocationInfo = new UserLocationInfo();
        userLocationInfo.setUid(ParameterThreadLocal.getUid());
        userLocationInfo.setScene(resignLocationInfoInsertReq.getReSignScene());
        userLocationInfo.setBusinessType(resignLocationInfoInsertReq.getBusinessType());
        userLocationInfo.setAssetBank(resignLocationInfoInsertReq.getAssetBank());
        userLocationInfo.setAssetId(resignLocationInfoInsertReq.getAssetProductId());
        userLocationInfo.setAddressLable(resignLocationInfoInsertReq.getAddressLable());
        userLocationInfo.setSelectedContentDesc(resignLocationInfoInsertReq.getSelectedContentDesc());
        userLocationInfo.setCreatedAt(new Date());
        userLocationInfo.setUpdatedAt(new Date());
        userLocationInfoMapper.insertSelective(userLocationInfo);
    }
}
