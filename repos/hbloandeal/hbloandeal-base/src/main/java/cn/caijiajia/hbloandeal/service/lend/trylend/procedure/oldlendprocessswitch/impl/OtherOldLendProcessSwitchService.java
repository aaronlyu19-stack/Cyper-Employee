package cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch.impl;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.service.lend.trylend.UserLendDataService;
import cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch.IOldLendProcessSwitchService;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.loanproduct.common.constant.LendTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @ClassName OtherService
 * @Description 其他方法判断是否走借款老逻辑
 * @Author wangzhenbin
 * @Date 2019/6/12 2:10 PM
 * @Version 1.0
 **/
@Service
public class OtherOldLendProcessSwitchService implements IOldLendProcessSwitchService {

    @Autowired
    private Configs configs;

    @Autowired
    private UserLendDataService userLendDataService;

    @Override
    public boolean needSwitchToOldLendProcess(TryLendReq tryLendReq) {
        if (isPreLend(tryLendReq)) {
            return true;
        }

        if (isSpecialBusinessType(tryLendReq)) {
            return true;
        }

        return false;
    }

    public Boolean isPreLend(TryLendReq tryLendReq){
        if (LendTypeEnum.PRELOAN.name().equals(tryLendReq.getLendType())){
            return true;
        }
        return false;
    }

    public Boolean switchByConfPlus(){
        if (configs.getLoanSelectConfig() != null && configs.getLoanSelectConfig() == 1) {
            return true;
        }
        return false;
    }

    public Boolean isSpecialBusinessType(TryLendReq tryLendReq){
        List<String> bizTypeList = configs.getSpecialBusinessTypeConfig();
        if (CollectionUtils.isEmpty(bizTypeList)){
            return false;
        }
        for (String bizType : bizTypeList){
            if(bizType.equals(tryLendReq.getBusinessType())){
                return true;
            }
        }
        return false;
    }
}
