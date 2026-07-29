package cn.caijiajia.user.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.Id;
import java.util.Date;

/**
 * UserExtendInfo
 *
 * @author huangchengkang
 * @see 2025/3/24 11:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "user_extend_info")
public class UserExtendInfo {
    @Id
    private Long id;
    private String uid;
    private Integer brPaySetFlag;
    private String email;
    private String pushSwitchConfig;
    private String recommendSwitch;
    private Date createdAt;
    private Date updatedAt;
}
