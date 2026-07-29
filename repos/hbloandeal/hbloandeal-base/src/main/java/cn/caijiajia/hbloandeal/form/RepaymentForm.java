package cn.caijiajia.hbloandeal.form;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by chencheng on 2018/1/2.
 */
@Setter
@Getter
@Builder
public class RepaymentForm {

    private String pageIndex;

    private String sessionId;

    private String uid;

    private String orderId;
}
