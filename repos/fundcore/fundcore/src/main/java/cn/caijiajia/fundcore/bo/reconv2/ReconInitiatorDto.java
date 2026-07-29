package cn.caijiajia.fundcore.bo.reconv2;


import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.ReconForceScene;
import lombok.*;

import java.util.List;

/**
 * @author liuhai
 * @Date : 2022/7/27
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ReconInitiatorDto {
    private String reconOrderDate;
    private ReconFileType reconType;
    private ReconForceScene forceScene;
    private String bank;
    private String assetId;
    private String encoding = "UTF-8";
    private Integer maxPeerCount = 1;
    private Integer batchSaveSize = 500;
    private Integer batchHandleSize = 10000;
    private Integer threadNum = 6;
    private boolean forceBack = false;
    private List<String> appointedDay;
    private Integer timeInterval = -1;

    /**
     * 联合贷子资金包集合
     */
    private List<String> subAssetIds;

    /**
     * 对账订单类型
     * 1: MASTER 主订单
     * 2: SUB 子订单
     */
    private String jointLoanOrderType;


    private String redisKey;

    /**
     * 是否校验对账数据状态，用于判断repay_recon是否有异常的数据，需要执行对账
     */
    private boolean checkReconStatus = false;

}
