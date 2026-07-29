package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LockUserReq {

    @NotEmpty
    private String uid;

    @NotEmpty
    private String mobile;
}
