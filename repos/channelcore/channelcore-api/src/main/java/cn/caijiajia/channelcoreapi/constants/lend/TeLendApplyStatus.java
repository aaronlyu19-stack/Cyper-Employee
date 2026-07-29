package cn.caijiajia.channelcoreapi.constants.lend;

import java.util.Arrays;

import org.springframework.lang.NonNull;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <strong>TE审核状态</strong>
 * 
 * 文档：http://wiki.caijj.net/pages/viewpage.action?pageId=357569906#id-蚂蚁融担API-交易流程设计-5.3贷中结果查询
 * 
 * @author shaowei.duan
 */
@Getter
@AllArgsConstructor
public enum TeLendApplyStatus {
	
	NOT_FOUNT("not_found","订单未生成"),
	INIT("init","订单未生成"),
	CONFIRMED("confirmed","已确认"),
	CANCELED("canceled","已取消"),
	LENT("lent","已放款"),
	CREDITING("crediting","授信中"),
	LENDING("lending","放款中"),
	AUDITED("audited","风控审核通过"),
	REJECTED("rejected","审核拒绝"),
	SIGNING("signing","协议签约中"),
	AUDITING("auditing","风控审核中"),
	LENDFAILED("lendFailed","放款失败"),
	LENDHOLD("lendHold","借款hold帐")
	;
	private final String applyStatus;
    private final String desc;
    
    /**
     * 是否终态
     */
    public static boolean isTerminalStatus(@NonNull TeLendApplyStatus teLendApplyStatus) {
        return NOT_FOUNT.equals(teLendApplyStatus) || REJECTED.equals(teLendApplyStatus) || LENT.equals(teLendApplyStatus);
    }
    /**
     * 借款失败
     */
    public static boolean isLendFailed(@NonNull TeLendApplyStatus teLendApplyStatus) {
    	return NOT_FOUNT.equals(teLendApplyStatus) || REJECTED.equals(teLendApplyStatus) || CANCELED.equals(teLendApplyStatus)
    			|| LENDFAILED.equals(teLendApplyStatus);
    }
    
    
    public static TeLendApplyStatus instance(String applyStatus){
        return Arrays.stream(values()).filter(it->it.getApplyStatus().equals(applyStatus))
        		.findFirst().orElse(null);
    }
    
}
