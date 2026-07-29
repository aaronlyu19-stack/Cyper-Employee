package cn.caijiajia.hbloandeal.card.req.resp;

import lombok.*;

/**
 * 验证动码返回
 *
 * @author gyk
 * @date 2022/5/19 5:49 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyVCodeResp {

    /** 是否需要查询异步绑卡结果 */
    private boolean needQueryResult;

    /** 轮询间隔 单位秒 */
    private Integer pollingInterval;

    /** 轮询超时时间 单位秒*/
    private Integer pollingTimeOut;

    /** 绑卡处理流水号 */
    private String transSerial;

    /** 主标题 */
    private String title;

    /** 副标题 */
    private String subTitle;

}
