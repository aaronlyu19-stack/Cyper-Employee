package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.totalaccount;

import java.util.Date;
import java.util.List;

public interface ITotalAccountResolveService {

    List<String> getTotalAccountItem(String bank, Date execDt);

}
