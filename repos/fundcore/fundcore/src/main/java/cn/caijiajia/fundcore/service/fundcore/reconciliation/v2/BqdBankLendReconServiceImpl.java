package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * 青岛银行新系统放款对账service
 * @author wangyue
 */
@Service("bqdBankLendReconService")
public class BqdBankLendReconServiceImpl extends LendReconService {

    /**
     * 根据transSerial查询订单
     */
    @Override
    protected StageOrderExample getStageOrderExample(JSONObject object) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andTransSerialEqualTo(object.getString(ReconConstants.TRANS_ID))
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return example;
    }
}
