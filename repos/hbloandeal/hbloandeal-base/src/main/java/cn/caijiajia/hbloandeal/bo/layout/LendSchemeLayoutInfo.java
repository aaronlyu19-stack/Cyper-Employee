package cn.caijiajia.hbloandeal.bo.layout;

import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LendSchemeLayoutInfo {

    //数据源
    private LendDataSource lendDataSource;

    //本次流程需要处理的组件(仅供每个loop子流程使用)
    private LendLayoutComponent executeComponent;

    //试算页面组件列表:维度为从cms获取的列表，拍平前
    private List<LendLayoutComponent> cmsLendLayoutComponentList;

    //试算页面组件列表:维度为每个组件,把cms获取的组件拍平后，供服务端循环构建内部使用
    private List<LendLayoutComponent> lendLayoutComponentList;

    //试算页面组件列表:维度为对H5客户端，展示使用
    private List<LendLayoutComponent> resultLayoutComponentList;

    // 是否并行组件化
    private boolean isParallel = false;
}
