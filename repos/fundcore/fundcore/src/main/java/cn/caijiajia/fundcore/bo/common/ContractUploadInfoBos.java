package cn.caijiajia.fundcore.bo.common;


import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.domain.StageOrder;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 合同生成结果
 *
 * @Author wangjingyuan
 * @Date 2019-05-09 13:50
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractUploadInfoBos implements IBankAware {

    private String bank;

    /**
     * 合同信息列表
     */
    private List<ContractInfoBo> orders;

    @Data
    public static class ContractInfoBo {

        private String bizSerial;

        private String uid;

        private String loanReceiptNo;

        private String assetId;

        public ContractInfoBo(StageOrder order) {
            this.bizSerial = order.getStageOrderNo();
            this.uid = order.getUid();
            this.loanReceiptNo = order.getLoanReceiptNo();
            this.assetId = order.getAssetId();
        }

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }
    }
}