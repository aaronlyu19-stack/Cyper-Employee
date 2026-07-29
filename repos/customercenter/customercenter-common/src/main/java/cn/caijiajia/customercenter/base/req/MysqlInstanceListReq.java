package cn.caijiajia.customercenter.base.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MysqlInstanceListReq {

    private String condition1;

    private String condition2;

    private int pageNum;

    private int pageSize;
}
