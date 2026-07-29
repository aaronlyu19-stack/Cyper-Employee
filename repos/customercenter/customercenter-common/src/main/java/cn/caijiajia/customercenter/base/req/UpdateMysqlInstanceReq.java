package cn.caijiajia.customercenter.base.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMysqlInstanceReq {

    private String code;

    private String name;

}
