package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * IP
 *
 * @author gyk
 * @date 2023/8/25 下午1:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IpConfigBo {

    /**
     * 前缀地址
     */
    private String ip;

    /**
     * 后缀地址段-起始
     */
    private String start;

    /**
     * 后缀地址段-终止
     */
    private String end;

    /**
     * 全量地址集合
     */
    private List<String> ipList;

}
