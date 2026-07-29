package cn.caijiajia.payment.domain.bo.common.card;

import cn.caijiajia.payment.common.bo.BindCardBankInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashSet;
import java.util.List;

/**
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
public class BindCardSupportBanksBo {

    private Integer hbCode;
    /**
     * code
     */
    private String code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 支持绑卡的银行信息
     */
    private List<BindCardBankInfo> bindCardBankInfoList = Lists.newArrayList();

    /**
     * 添加新的银行列表
     * @param bindCardBankInfoList 新的银行列表
     */
    public void addBankList(List<BindCardBankInfo> bindCardBankInfoList){
        if (CollectionUtils.isNotEmpty(bindCardBankInfoList)) {
            this.bindCardBankInfoList.addAll(bindCardBankInfoList);
        }
    }

    /**
     * 去除重复元素
     */
    public void removeDuplicate(){
        if(CollectionUtils.isNotEmpty(this.bindCardBankInfoList)){
            HashSet<BindCardBankInfo> bindCardBankInfoSet = Sets.newHashSet(this.bindCardBankInfoList);
            this.bindCardBankInfoList.clear();
            this.bindCardBankInfoList.addAll(bindCardBankInfoSet);

        }
    }

}
