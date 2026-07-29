package cn.caijiajia.hbloandeal.common.req;

import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/10/22
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLimitReq {

    private String uid;

    private List<String> bussinessTypes;
}
