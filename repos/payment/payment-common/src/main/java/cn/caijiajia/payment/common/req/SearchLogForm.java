package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by roderickWang on 1/19/16.
 */
@ApiModel(value = "支付交易结果查询接口，交易场景：代收、代付类交易结果查询")
public class SearchLogForm {

    @ApiModelProperty(value = "交易申请流水号", required = true)
    private String bizSerial;
    private String bizCode;
    /**
     * 必填
     */
    private String transSerial;
    private boolean forceQuery;

    /**
     * 可选
     */
    private String uid;

    /**
     * 交易类型，必填
     */
    @ApiModelProperty(value = "交易类型", required = true, example = "MERCH_PAY,代付类")
    private TransType transType;

    /**
     * 动态视图埋点日志，使用场景：代收，代付交易结果查询
     */
    private String lifeToken;

    /**
     * 主体：小贷，还呗
     */
    @Getter
    @Setter
    @ApiModelProperty(value = "主体：小贷，还呗")
    private EntityTypeEnum entityTypeEnum;

    public boolean isForceQuery() {
        return forceQuery;
    }

    public void setForceQuery(boolean forceQuery) {
        this.forceQuery = forceQuery;
    }

    public SearchLogForm() {
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

	public String getTransSerial() {
		return transSerial;
	}

	public void setTransSerial(String transSerial) {
		this.transSerial = transSerial;
	}

    public TransType getTransType() {
        return transType;
    }

    public void setTransType(TransType transType) {
        this.transType = transType;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getLifeToken() {
        return lifeToken;
    }

    public void setLifeToken(String lifeToken) {
        this.lifeToken = lifeToken;
    }
}
