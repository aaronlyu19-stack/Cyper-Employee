package cn.caijiajia.channelcore.openapi.entity.nwd;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * 你我贷绑卡签约查询响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
public class NwdQueryCardResponse extends RestFulResponseBody implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = -231198831096299669L;

    /**
     * 是否支持换绑卡,0不支持（默认），1支持
     */
    private Integer repBindingCard;
    /**
     * 银行卡列表
     */
    private List<BankCard> bankList = new ArrayList<>();


    /**
     * 卡信息响应对象
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BankCard implements Serializable {

        private static final long serialVersionUID = -8228809312170802169L;
        /**
         * 绑卡签约状态；
         * 0.签约绑卡成功；（完成绑卡全流程）
         * 300201绑卡中；（表示当前某一步处于绑卡中）
         * 300202等待签约；（只完成部分绑卡）
         * 300203绑卡失败，银行卡有误；
         * 300204绑卡失败，短信验证码错误；
         * 300205绑卡失败，其它原因；
         * -1未绑卡；
         */
        private Integer status;
        /**
         * 当绑卡失败时，需要返回失败原因分类：
         * 1.绑卡失败，银行卡格式有误；
         * 2.绑卡失败，预留手机号和签约行预留手机号不一致；
         * 3.绑卡失败，签约人证件到期；
         * 绑卡失败，其它原因；
         */
        private String desc;
        /**
         * 银行卡号
         */
        private String cardNo;
        /**
         * 银行名称
         */
        private String bankName;
        /**
         * 预留手机号
         */
        private String phone;
        /**
         * 用户姓名
         */
        private String realName;
        /**
         * 银行编号
         */
        private Integer code;
        /**
         * 渠道签约号
         */
        private String signNo;
    }
}
