package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;

/**
 * @ClassName ContactInfo
 * @Description 贷中补件-通讯录信息
 * @Author wangzhenbin
 * @Date 2020-04-16 13:44
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfo {

    private String uid;

    /**
     * 是否强制补通讯录
     */
    private boolean forceSupplement;

    /**
     * 是否上传通讯录明细
     */
    private boolean uploadContactDetail;
}
