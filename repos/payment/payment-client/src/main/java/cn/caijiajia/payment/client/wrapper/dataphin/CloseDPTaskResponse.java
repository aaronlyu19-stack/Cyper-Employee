package cn.caijiajia.payment.client.wrapper.dataphin;

import cn.caijiajia.payment.common.enums.DataphinTaskExecuteStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CloseDPTaskResponse {

    private DataphinTaskExecuteStatusEnum dataphinTaskExecuteStatusEnum;
}
