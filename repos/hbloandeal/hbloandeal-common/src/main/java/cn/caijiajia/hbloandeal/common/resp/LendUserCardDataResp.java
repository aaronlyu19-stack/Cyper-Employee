package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.lendengine.common.resp.LendGetUserCardDataResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/6/16 2:05 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendUserCardDataResp {

    private LendGetUserCardDataResp lendGetUserCardDataResp;

    private String dataSource;

}
