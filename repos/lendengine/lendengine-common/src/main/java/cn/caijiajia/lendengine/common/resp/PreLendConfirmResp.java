package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LendConfirmInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendConfirmResp {

    private List<LendConfirmInfo> lendConfirmInfoList;



}
