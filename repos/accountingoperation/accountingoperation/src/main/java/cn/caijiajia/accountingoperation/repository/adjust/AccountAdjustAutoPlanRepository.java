package cn.caijiajia.accountingoperation.repository.adjust;

import cn.caijiajia.accountingoperation.domain.AccountAdjustAutoPlan;
import cn.caijiajia.accountingoperation.domain.AccountAdjustAutoPlanExample;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustAutoPlanMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-11-08 2:58 下午
 */
@Service
@Slf4j
public class AccountAdjustAutoPlanRepository {

    @Autowired
    private AccountAdjustAutoPlanMapper accountAdjustAutoPlanMapper;


    /**
     * 获取自动调增的工单
     * @param workOrderNos
     * @param autoAdjustStatus
     */
    public List<AccountAdjustAutoPlan> getAccountAdjustAutoPlanList(List<String> workOrderNos, List<String> autoAdjustStatus){
        if(CollectionUtils.isEmpty(workOrderNos)){
            return null;
        }
        AccountAdjustAutoPlanExample example = new AccountAdjustAutoPlanExample();
        example.createCriteria().andWorkOrderNoIn(workOrderNos).andAutoAdjustStatusIn(autoAdjustStatus);
        return accountAdjustAutoPlanMapper.selectByExample(example);
    }


}
