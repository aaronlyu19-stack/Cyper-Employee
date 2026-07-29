package cn.caijiajia.fundcore.bo.resp;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

/**
 * @author liuhai
 * @Date : 2022/7/26
 */
@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryBindCardResp implements IBaseResult {
    /**
     * 状态
     */
    private StatusEnum status;
    /**
     * 错误码
     */
    private String retCode;
    /**
     * 错误消息
     */
    private String retMsg;
    /**
     * 绑卡h5跳转地址
     */
    private String bindCardUrl;
    /**
     * 已绑卡信息
     */
    private List<BankCardDto> enableCardList;

}
