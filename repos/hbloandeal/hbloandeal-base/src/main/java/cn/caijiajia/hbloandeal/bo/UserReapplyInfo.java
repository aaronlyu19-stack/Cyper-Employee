package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.Date;

/**
 * Created by pengyue on 17/3/30.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserReapplyInfo {
    private String uid;
    private Byte status;
    private String steps;
    private Date effectiveEnd;
    private Date createdAt;
    private Date updatedAt;
}
