package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * 亿联放款对账
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 5:05 下午
 * @Version 1.0
 **/
@Service
public class YillionLendReconService extends LendReconService {

    /**
     * 查询订单
     *
     * @param object
     * @return
     */
    @Override
    protected StageOrderExample getStageOrderExample(JSONObject object) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andTransSerialEqualTo(object.getString(ReconConstants.TRANS_ID))
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return example;
    }
}
