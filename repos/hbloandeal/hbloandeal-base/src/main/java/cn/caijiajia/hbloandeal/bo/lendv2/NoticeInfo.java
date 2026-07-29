package cn.caijiajia.hbloandeal.bo.lendv2;

import lombok.*;

/**
 * @author shehong
 * @date 2019/11/29
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NoticeInfo {
    private String lendNotice;
    private String lendNoticeUrl;
    private String stageNotice;
    private String repaymentMethodNotice;
}
