package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;


public interface SettleAmountGroup extends SettleAmountService {
    SettleAmountService service(String bank);



    boolean register(SettleAmountService settleAmountService);

    default SettleAmountService service(){
        return service(DbKeyThreadlocalStore.getBankThreadLocal());
    };


}
