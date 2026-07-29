package cn.caijiajia.fundcore.bo.lend;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 创建资方放款订单的响应报文
 *
 * @author wangyue
 */
@Getter
@Setter
@Accessors(chain = true)
public class FundLendOrderResp implements IBaseResult {

    /**
     * 还呗订单号
     */
    private String hbOrderNo;

    /**
     * 资金方订单号
     */
    private String fundOrderNo;

    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 响应码
     */
    private String retCode;

    /**
     * 响应信息
     */
    private String retMsg;

    public String getHbOrderNo() {
        return hbOrderNo;
    }

    public void setHbOrderNo(String hbOrderNo) {
        this.hbOrderNo = hbOrderNo;
    }

    public String getFundOrderNo() {
        return fundOrderNo;
    }

    public void setFundOrderNo(String fundOrderNo) {
        this.fundOrderNo = fundOrderNo;
    }

    @Override
    public StatusEnum getStatus() {
        return status;
    }

    @Override
    public void setStatus(StatusEnum status) {
        this.status = status;
    }

    @Override
    public String getRetCode() {
        return retCode;
    }

    @Override
    public void setRetCode(String retCode) {
        this.retCode = retCode;
    }

    @Override
    public String getRetMsg() {
        return retMsg;
    }

    @Override
    public void setRetMsg(String retMsg) {
        this.retMsg = retMsg;
    }
}
