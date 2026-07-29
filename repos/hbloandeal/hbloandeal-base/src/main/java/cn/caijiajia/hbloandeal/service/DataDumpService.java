package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.lendengine.feignclient.LendEnginePreLoanFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName DataDumpService
 * @Author wangzhenbin
 * @Date 2019/8/29 3:02 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class DataDumpService {

    @Autowired
    private LendEnginePreLoanFeignClient lendEnginePreLoanFeignClient;

    public String deleteDataByUid(String uid) {
        return lendEnginePreLoanFeignClient.preLoanDataClear(uid);
    }


}
