package cn.caijiajia.lendengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckOpenAccountResp {

    private String openAccountUrl;          //开户url

    private boolean end;          //结束标示  true 表示全部结束
}
