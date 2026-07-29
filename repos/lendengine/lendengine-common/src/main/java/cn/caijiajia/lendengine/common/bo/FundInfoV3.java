package cn.caijiajia.lendengine.common.bo;

import com.google.common.collect.Maps;
import lombok.*;
import org.apache.commons.compress.utils.Lists;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FundInfoV3 {
	/**
	 * assetId- bank-assetId
	 */
	private Map<String, String> assetIdWithBankAssetIdDict = Maps.newHashMap();
	private Map<String, String> assetIdWithBankDict = Maps.newHashMap();

	/**
	 * weNa tc
	 * assetId-tcValue
	 * unit Ten thousand yuan
	 */
	private Map<String, Integer> tcWeNaAssetMap = Maps.newHashMap();

	/**
	 * tc from mysql slave
	 */
	private Map<String, Integer> tcAssetIdLeMap = Maps.newHashMap();

	/**
	 * support repayType
	 */
	private List<RepayTypeBoV3> assetRepayTypes = Lists.newArrayList();

	/**
	 * support stage
	 */
	private List<StageBoV3> assetStages = Lists.newArrayList();

	/**
	 * source tc bankAsset
	 */
	private List<String> processSourceTc = Lists.newArrayList();

	/**
	 * admission logic output
	 */
	private List<String> processAfterAdmissionOutput = Lists.newArrayList();

	/**
	 * pass admission
	 */
	private List<String> processAfterAdmission = Lists.newArrayList();

	/**
	 * pass tc
	 */
	private List<String> processAfterTc = Lists.newArrayList();

	/**
	 * hit bankList
	 */
	private List<String> processHitList = Lists.newArrayList();

	/**
	 * 可排序资金列表（列表1，REQ-34839 息费明细改造）：排序命中、可放款的 assetId 有序列表，
	 * 直接取策略输出 {@link HERouterOutput#sortable_asset_ids} 顺序，不二次重排。用于合成支持路由的资金列表（大列表）。
	 */
	private List<String> sortableFundAssetIds = Lists.newArrayList();

	/**
	 * 暂无头寸资金列表（即「列表2」，REQ-34839 息费明细改造）：月度排期资金包 − 头寸通过资金包，
	 * 用于合成支持路由的资金列表（大列表）；同时透出至路由日志监控，便于排查取数差集结果。
	 */
	private List<String> noPositionFundAssetIds = Lists.newArrayList();

	/**
	 * 支持路由的资金列表（即「大列表」，REQ-34839 息费明细改造）：
	 * (可排序资金列表 ∪ 暂无头寸资金列表) − {ZYB}，按 assetId 去重、当前路出资金包置首。
	 * 总开关关闭/未命中灰度时为 null/空，下游需兼容。前端按 inSortableFundList 标记优先取可排序资金列表。
	 */
	private List<String> routableFundAssetIds = Lists.newArrayList();

	/**
	 * fuse
	 */
	private Map<String, Boolean> fuseMap = new ConcurrentHashMap<>();
	/**
	 * without lendRule
	 */
	private List<String> withOutLendRules = Lists.newArrayList();

	/**
	 * with out yiDun strategy
	 */
	private List<String> withOutStrategies = Lists.newArrayList();

	/**
	 * 蚁盾bizFlow返回
	 */
	private Object yiDunResult;


	/**
	 * 资方支持的最大借款金额
	 */
	private Integer assetMaxLendLimit;

	/**
	 * 资方支持的最小借款金额
	 */
	private Integer assetMinLendLimit;
	/**
	 * 前置过滤日志
	 */
	private LinkedHashMap<String, List<String>> frontAdmissionLogMap = new LinkedHashMap<>();

	/**
	 * 策略前置过滤数据
	 */
	private LinkedHashMap<String, LinkedHashMap<String, Object>> filterLogicLog = new LinkedHashMap<>();

	/**
	 * 装配前置过滤日志
	 */
	private LinkedHashMap<String, String> preAssembleLogMap = new LinkedHashMap<>();

	/**
	 * 资方打标结果
	 */
	private FundModeSplResultBo fundModeSplResultBo = new FundModeSplResultBo();

	/**
	 * Hengine 排序策略输出
	 */
	private HERouterOutput herouterOutput;

	private String bank;
	private String assetId;
	private Integer stage;
	private String repayTyeCode;
	/**
	 * 是否可以使用权益
	 */
	private Boolean canUseEquity;

	private String hitKey;
	private LinkedHashMap<String, Boolean> downGradeFlagMap = new LinkedHashMap<>();
	private LinkedHashMap<String, List<String>> downGradeHitList = new LinkedHashMap<>();
	private boolean stFlag = false;

	private Map<String, SparkingFundEntity> sparkEntityMap = new HashMap<>();
	/**
	 * 明细透传
	 */
	private Object aiVmDetail;

}
