package cn.caijiajia.repayfront.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MysqlInstance {

    private Integer id;

    private String code;

    private String name;

    private Boolean isSlave;

    private String address;

    private String createdBy;
}
