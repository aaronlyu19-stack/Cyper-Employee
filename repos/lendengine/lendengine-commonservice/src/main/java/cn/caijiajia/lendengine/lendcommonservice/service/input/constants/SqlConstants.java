package cn.caijiajia.lendengine.lendcommonservice.service.input.constants;

public class SqlConstants {

	public final static String TC_SQL2 = "SELECT\n" +
			"\ta.asset_bank AS bank,\n" +
			"\ta.asset_product_id AS assetId,\n" +
			"\taccount_type AS accountType,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE)\n" +
			"\t\t\t\t\tor(a.apply_status = 'lent'\n" +
			"\t\t\t\t\t\tAND updated_at > CURRENT_DATE) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS totalAmount,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN a.apply_status in('lent') THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS successAmount,\n" +
			"\tcount(\n" +
			"\t\tCASE WHEN a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting') THEN\n" +
			"\t\t\t1\n" +
			"\t\tELSE\n" +
			"\t\t\tNULL\n" +
			"\t\tEND) AS lendOnWayCnt,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS dockingTotalAmount\n" +
			"FROM (\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.created_at > CURRENT_DATE\n" +
			"\tUNION ALL\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.updated_at > CURRENT_DATE\n" +
			"\t\tAND created_at > date_add(CURRENT_DATE, interval - 4 DAY)\n" +
			"\t\tAND created_at < CURRENT_DATE\n" +
			"\t\tAND a.apply_status = 'lent') a\n" +
			"GROUP BY\n" +
			"\ta.asset_bank,\n" +
			"\ta.asset_product_id,\n" +
			"\taccount_type\n" +
			"ORDER BY\n" +
			"\ta.asset_bank";


	public final static String TC_SQL3 = "SELECT\n" +
			"\ta.asset_bank AS bank,\n" +
			"\ta.asset_product_id AS assetId,\n" +
			"\taccount_type AS accountType,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE)\n" +
			"\t\t\t\t\tor(a.apply_status = 'lent'\n" +
			"\t\t\t\t\t\tAND updated_at > CURRENT_DATE) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS totalAmount,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN a.apply_status in('lent') THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS successAmount,\n" +
			"\tcount(\n" +
			"\t\tCASE WHEN a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting') THEN\n" +
			"\t\t\t1\n" +
			"\t\tELSE\n" +
			"\t\t\tNULL\n" +
			"\t\tEND) AS lendOnWayCnt,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE\n" +
			"\t\t\t\t\tAND created_at < DATE_FORMAT(now(), '%Y-%m-%d %H:00:00')\n" +
			"\t\t\t\t\tor(a.apply_status = 'lent'\n" +
			"\t\t\t\t\t\tAND updated_at > CURRENT_DATE\n" +
			"\t\t\t\t\t\tAND updated_at < DATE_FORMAT(now(), '%Y-%m-%d %H:00:00'))) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS last1hLendTotalAmount,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS dockingTotalAmount\n" +
			"FROM (\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.created_at > CURRENT_DATE\n" +
			"\t\tand(asset_bank <> 'FOCUS_LOAN'\n" +
			"\t\t\tor(asset_bank = 'FOCUS_LOAN'\n" +
			"\t\t\t\tAND account_type NOT in('ENJOY_PAY', 'FUN_PAY')))\n" +
			"\tUNION ALL\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.updated_at > CURRENT_DATE\n" +
			"\t\tAND created_at > date_add(CURRENT_DATE, interval - 4 DAY)\n" +
			"\t\tAND created_at < CURRENT_DATE\n" +
			"\t\tAND a.apply_status = 'lent'\n" +
			"\t\tand(asset_bank <> 'FOCUS_LOAN'\n" +
			"\t\t\tor(asset_bank = 'FOCUS_LOAN'\n" +
			"\t\t\t\tAND account_type NOT in('ENJOY_PAY', 'FUN_PAY')))) a\n" +
			"GROUP BY\n" +
			"\ta.asset_bank,\n" +
			"\ta.asset_product_id,\n" +
			"\taccount_type\n" +
			"ORDER BY\n" +
			"\ta.asset_bank";






	public static final String TC_SQL_5 = "SELECT\n" +
			"\ta.asset_bank AS bank,\n" +
			"\ta.asset_product_id AS assetId,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE)\n" +
			"\t\t\t\t\tor(a.apply_status = 'lent'\n" +
			"\t\t\t\t\t\tAND updated_at > CURRENT_DATE) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS totalAmount,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN a.apply_status in('lent') THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS successAmount,\n" +
			"\tcount(\n" +
			"\t\tCASE WHEN a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting') THEN\n" +
			"\t\t\t1\n" +
			"\t\tELSE\n" +
			"\t\t\tNULL\n" +
			"\t\tEND) AS lendOnWayCnt,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending', 'auditing', 'equityHold', 'pushHold', 'audited', 'confirmed','crediting')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE\n" +
			"\t\t\t\t\tAND created_at < DATE_FORMAT(now(), '%Y-%m-%d %H:00:00')\n" +
			"\t\t\t\t\tor(a.apply_status = 'lent'\n" +
			"\t\t\t\t\t\tAND updated_at > CURRENT_DATE\n" +
			"\t\t\t\t\t\tAND updated_at < DATE_FORMAT(now(), '%Y-%m-%d %H:00:00'))) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS last1hLendTotalAmount,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN (a.apply_status in('lending')\n" +
			"\t\t\t\t\tAND created_at > CURRENT_DATE) THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS dockingTotalAmount,\n" +
			"\tcount(\n" +
			"\t\tCASE WHEN apply_status = 'lent' THEN\n" +
			"\t\t\t1\n" +
			"\t\tELSE\n" +
			"\t\t\tNULL\n" +
			"\t\tEND) / count(\n" +
			"\t\tCASE WHEN apply_status <> 'rejected' THEN\n" +
			"\t\t\t1\n" +
			"\t\tELSE\n" +
			"\t\t\tNULL\n" +
			"\t\tEND) AS successRate\n" +
			"FROM (\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.created_at > CURRENT_DATE\n" +
			"\t\tand(asset_bank <> 'FOCUS_LOAN'\n" +
			"\t\t\tor(asset_bank = 'FOCUS_LOAN'\n" +
			"\t\t\t\tAND account_type NOT in('ENJOY_PAY', 'FUN_PAY')))\n" +
			"\tUNION ALL\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.updated_at > CURRENT_DATE\n" +
			"\t\tAND created_at > date_add(CURRENT_DATE, interval - 4 DAY)\n" +
			"\t\tAND created_at < CURRENT_DATE\n" +
			"\t\tAND a.apply_status = 'lent'\n" +
			"\t\tand(asset_bank <> 'FOCUS_LOAN'\n" +
			"\t\t\tor(asset_bank = 'FOCUS_LOAN'\n" +
			"\t\t\t\tAND account_type NOT in('ENJOY_PAY', 'FUN_PAY')))\n" +
			"\tUNION ALL\n" +
			"\tSELECT\n" +
			"\t\tb.asset_bank,\n" +
			"\t\tb.asset_product_id,\n" +
			"\t\t0,\n" +
			"\t\ta.created_at,\n" +
			"\t\ta.updated_at,\n" +
			"\t\tb.lend_status AS apply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a,\n" +
			"\t\tt_lend_record b\n" +
			"\tWHERE\n" +
			"\t\ta.updated_at > CURRENT_DATE\n" +
			"\t\tAND b.updated_at > CURRENT_DATE\n" +
			"\t\tAND a.order_no = b.order_no\n" +
			"\t\tAND b.lend_status = 'lendFailed'\n" +
			"\t\tAND a.apply_status <> 'rejected'\n" +
			"\t\tand(a.asset_bank <> b.asset_bank\n" +
			"\t\t\tOR b.created_at < CURRENT_DATE)\n" +
			"\t\tand(a.asset_bank <> 'FOCUS_LOAN'\n" +
			"\t\t\tor(a.asset_bank = 'FOCUS_LOAN'\n" +
			"\t\t\t\tAND account_type NOT in('ENJOY_PAY', 'FUN_PAY')))) a\n" +
			"GROUP BY\n" +
			"\ta.asset_bank,\n" +
			"\ta.asset_product_id\n" +
			"ORDER BY\n" +
			"\ta.asset_bank";




	public final static String SQL_TOTAL_1 = "SELECT\n" +
			"\tcoalesce(count(\n" +
			"\t\t\tCASE WHEN apply_status = 'lent'\n" +
			"\t\t\t\tAND updated_at > DATE_SUB(now(), INTERVAL 10 MINUTE) THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND) / count(\n" +
			"\t\t\tCASE WHEN apply_status <> 'rejected'\n" +
			"\t\t\t\tAND updated_at > DATE_SUB(now(), INTERVAL 10 MINUTE) THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND), 0) AS _10mSuccessRate,\n" +
			"\tcoalesce(count(\n" +
			"\t\t\tCASE WHEN apply_status = 'lent'\n" +
			"\t\t\t\tAND updated_at > DATE_SUB(now(), INTERVAL 30 MINUTE) THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND) / count(\n" +
			"\t\t\tCASE WHEN apply_status <> 'rejected'\n" +
			"\t\t\t\tAND updated_at > DATE_SUB(now(), INTERVAL 30 MINUTE) THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND), 0) AS _30mSuccessRate,\n" +
			"\tcoalesce(count(\n" +
			"\t\t\tCASE WHEN apply_status = 'lent'\n" +
			"\t\t\t\tAND updated_at > DATE_SUB(now(), INTERVAL 60 MINUTE) THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND) / count(\n" +
			"\t\t\tCASE WHEN apply_status <> 'rejected'\n" +
			"\t\t\t\tAND updated_at > DATE_SUB(now(), INTERVAL 60 MINUTE) THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND), 0) AS _60mSuccessRate,\n" +
			"\tcoalesce(count(\n" +
			"\t\t\tCASE WHEN apply_status = 'lent' THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND) / count(\n" +
			"\t\t\tCASE WHEN apply_status <> 'rejected' THEN\n" +
			"\t\t\t\t1\n" +
			"\t\t\tELSE\n" +
			"\t\t\t\tNULL\n" +
			"\t\t\tEND), 0) AS allSuccessRate,\n" +
			"\tround(coalesce(sum(\n" +
			"\t\t\t\tCASE WHEN a.apply_status in('lent') THEN\n" +
			"\t\t\t\t\ta.lend_amount\n" +
			"\t\t\t\tELSE\n" +
			"\t\t\t\t\t0\n" +
			"\t\t\t\tEND) / 100, 0)) AS AllBankSuccessAmount\n" +
			"FROM (\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.created_at > CURRENT_DATE\n" +
			"\t\tAND account_type NOT in('TRAFFIC_TRANSFER', 'TT_CASH','API_LIGHT')\n" +
			"\t\tAND apply_status in('lent', 'lendFailed')\n" +
			"\t\tAND asset_bank IS NOT NULL\n" +
			"\tUNION ALL\n" +
			"\tSELECT\n" +
			"\t\tasset_bank,\n" +
			"\t\tasset_product_id,\n" +
			"\t\tlend_amount,\n" +
			"\t\tcreated_at,\n" +
			"\t\tupdated_at,\n" +
			"\t\tapply_status,\n" +
			"\t\taccount_type\n" +
			"\tFROM\n" +
			"\t\tt_lend_apply a\n" +
			"\tWHERE\n" +
			"\t\ta.updated_at > CURRENT_DATE\n" +
			"\t\tAND created_at > date_add(CURRENT_DATE, interval - 4 DAY)\n" +
			"\t\tAND created_at < CURRENT_DATE\n" +
			"\t\tAND a.apply_status = 'lent'\n" +
			"\t\tAND account_type NOT in('TRAFFIC_TRANSFER', 'TT_CASH','API_LIGHT')\n" +
			"\t\tAND apply_status in('lent', 'lendFailed')\n" +
			"\t\tAND asset_bank IS NOT NULL) a";

	public final static String SQL_HEAVY_LEND_INFO = "select \n" +
			"sum(lend_amount )/100 push_amount_today,\n" +
			"sum(case when lend_status = 'lent' then lend_amount/100 else 0 end) as lend_amount_today,\n" +
			"sum(case when lend_status = 'lent' then 1 else 0 end) as lend_orders_today,\n" +
			"sum(case when created_at >= date_sub(now(),interval 30 minute) then lend_amount/100 else 0 end) as push_amount_30m,\n" +
			"sum(case when created_at >= date_sub(now(),interval 30 minute) then 1 else 0 end) as push_orders_30m,\n" +
			"sum(case when updated_at >= date_sub(now(),interval 30 minute) and lend_status = 'lent' then 1 else 0 end)/\n" +
			"sum(case when updated_at >= date_sub(now(),interval 30 minute) then 1 else 0 end) as success_rate_30m,\n" +
			"sum(case when created_at >= date_sub(now(),interval 10 minute) then lend_amount/100 else 0 end) as push_amount_10m,\n" +
			"sum(case when created_at >= date_sub(now(),interval 10 minute) then 1 else 0 end) as push_orders_10m,\n" +
			"sum(case when updated_at >= date_sub(now(),interval 10 minute) and lend_status = 'lent' then 1 else 0 end)/\n" +
			"sum(case when updated_at >= date_sub(now(),interval 10 minute) then 1 else 0 end) as success_rate_10m,\n" +
			"sum(case when created_at >= date_sub(now(),interval 60 minute) then lend_amount/100 else 0 end) as push_amount_60m,\n" +
			"sum(case when created_at >= date_sub(now(),interval 60 minute) then 1 else 0 end) as push_orders_60m,\n" +
			"sum(case when updated_at >= date_sub(now(),interval 60 minute) and lend_status = 'lent' then 1 else 0 end)/\n" +
			"sum(case when updated_at >= date_sub(now(),interval 60 minute) then 1 else 0 end) as success_rate_60m\n" +
			"from t_lend_record\n" +
			"where updated_at >= CURRENT_DATE\n" +
			"and (lend_status in ('lent','lending') or status_desc like '「BG」%')\n" +
			"and (order_no like 'CH%' OR order_no like 'BT%' OR order_no like 'AS%' or order_no like 'HE%' or order_no like 'BL%')";
}
