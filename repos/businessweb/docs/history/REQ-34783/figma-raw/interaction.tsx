// ============================================================
// Figma 原始设计稿代码 — 提前结清弹窗 / 交互说明
// 由 c-req-analyze skill 自动提取，请勿手动编辑
// 源文件：提前还款-问卷弹窗
// ============================================================

// --- 交互规则-Q1初始态 (node-id: 2036:652) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-652&m=dev
export default function Q1() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:652"
      data-name="交互规则-Q1初始态"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:653"
      >
        Q1初始态
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:654"
      >
        <p className="leading-[normal] mb-0">1. 默认无选中项。</p>
        <p className="leading-[normal] mb-0">
          2. 点击任一有效选项：进入选中态。
        </p>
        <p className="leading-[normal] mb-0">
          3. 点击主按钮“下一题”：未选中时不可进入下一题。
        </p>
        <p className="leading-[normal]">
          4. 点击底部“取消”：关闭弹窗，返回父级页面。
        </p>
      </div>
    </div>
  );
}

// --- 交互规则-Q1已选中 (node-id: 2036:655) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-655&m=dev
export function Q1_655() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:655"
      data-name="交互规则-Q1已选中"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:656"
      >
        Q1已选中
      </p>
      <div
        className="leading-[0] min-w-full relative shrink-0 text-[#333] text-[13px] w-[min-content]"
        data-node-id="2036:657"
      >
        <p className="leading-[normal] mb-0">
          1. 点击其他有效选项：切换选中项。
        </p>
        <p className="leading-[normal] mb-0">
          2. 点击主按钮“下一题”：进入 Q2 中间题。
        </p>
        <p className="leading-[normal]">
          3. 点击底部“取消”：关闭弹窗，返回父级页面，不保存表单的选择记录。
        </p>
      </div>
    </div>
  );
}

// --- 交互规则-Q2中间题 (node-id: 2036:658) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-658&m=dev
export function Q2_658() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:658"
      data-name="交互规则-Q2中间题"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:659"
      >
        Q2中间题
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:660"
      >
        <p className="leading-[normal] mb-0">1. 当前题为中间步骤。</p>
        <p className="leading-[normal] mb-0">
          2. 点击任一有效选项：更新当前题选中项。
        </p>
        <p className="leading-[normal]">
          3. 点击主按钮“下一题”：进入下一题状态页。
        </p>
      </div>
    </div>
  );
}

// --- 交互规则-未选中提示页 (node-id: 2036:661) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E7%AA%97?node-id=2036-661&m=dev
export function Component_661() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:661"
      data-name="交互规则-未选中提示页"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:662"
      >
        未选中提示页
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:663"
      >
        <p className="leading-[normal] mb-0">
          1. 用于表达“未选择就尝试进入下一步”的校验反馈。
        </p>
        <p className="leading-[normal] mb-0">2. 保持当前题停留。</p>
        <p className="leading-[normal]">
          3. Toast 自动消失后，用户继续选择当前题选项。
        </p>
      </div>
    </div>
  );
}

// --- 交互规则-最后一题已选中 (node-id: 2036:664) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-664&m=dev
export function Component_664() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:664"
      data-name="交互规则-最后一题已选中"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:665"
      >
        最后一题已选中
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:666"
      >
        <p className="leading-[normal] mb-0">
          1. 点击其他有效选项：切换选中项。
        </p>
        <p className="leading-[normal] mb-0">
          2. 点击主按钮“提交问卷”：进入全屏 Loading。
        </p>
        <p className="leading-[normal]">
          3. Loading 完成后，进入提前还款后续流程。
        </p>
      </div>
    </div>
  );
}

// --- 交互规则-单题已选中 (node-id: 2036:667) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-667&m=dev
export function Component_667() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:667"
      data-name="交互规则-单题已选中"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:668"
      >
        单题已选中
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:669"
      >
        <p className="leading-[normal] mb-0">1. 单题场景不展示进度。</p>
        <p className="leading-[normal] mb-0">
          2. 点击其他有效选项：切换选中项。
        </p>
        <p className="leading-[normal] mb-0">
          3. 点击主按钮“提交问卷”：进入全屏 Loading，随后进入提前还款后续流程。
        </p>
        <p className="leading-[normal]">
          4. 点击底部“取消”：关闭弹窗，返回父级页面。
        </p>
      </div>
    </div>
  );
}

// --- 交互规则-全屏Loading (node-id: 2036:670) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-670&m=dev
export function Loading_670() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:670"
      data-name="交互规则-全屏Loading"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:671"
      >
        全屏Loading
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:672"
      >
        <p className="leading-[normal] mb-0">
          1. 点击“提交问卷”，打包提交题目表单；
        </p>
        <ol className="list-decimal" start="2">
          <li className="ms-[19.5px]">
            <span className="leading-[normal]">提交过程加载使用全局加载。</span>
          </li>
        </ol>
      </div>
    </div>
  );
}

// --- 交互规则-提交失败Toast (node-id: 2036:673) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-673&m=dev
export function Toast_673() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:673"
      data-name="交互规则-提交失败Toast"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:674"
      >
        提交失败Toast
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[308px]"
        data-node-id="2036:675"
      >
        <p className="leading-[normal] mb-0">
          1. 提交失败时，在当前问卷页上方展示 Toast：提交失败，请重试。
        </p>
        <p className="leading-[normal] mb-0">
          2. Toast 自动消失后，返回当前题可交互状态。
        </p>
        <p className="leading-[normal]">3. 用户可重新选择或再次点击提交。</p>
      </div>
    </div>
  );
}

// --- 交互规则-全局规则 (node-id: 2036:649) ---
// Figma: https://www.figma.com/design/fGU2VMLM41pjVVtm2JM0Ag/%E6%8F%90%E5%89%8D%E8%BF%98%E6%AC%BE-%E9%97%AE%E5%8D%B7%E5%BC%B9%E7%AA%97?node-id=2036-649&m=dev
export function Component_649() {
  return (
    <div
      className="[word-break:break-word] bg-white border border-[#ddeaf5] border-solid content-stretch flex flex-col font-['PingFang_SC:Regular'] gap-[10px] items-start not-italic overflow-clip p-[16px] relative rounded-[12px] size-full"
      data-node-id="2036:649"
      data-name="交互规则-全局规则"
    >
      <p
        className="leading-[normal] relative shrink-0 text-[#1d96e5] text-[16px] w-[308px]"
        data-node-id="2036:650"
      >
        全局规则
      </p>
      <div
        className="leading-[0] relative shrink-0 text-[#333] text-[13px] w-[857px]"
        data-node-id="2036:651"
      >
        <p className="mb-0">
          <span className="font-['PingFang_SC:Regular'] leading-[24px] text-[#fe0a0a]">
            1.
            点击蒙层：关闭弹窗，返回父级页面。【如果不缓存题目操作不建议：影响体验】，
          </span>
          <span className="font-['PingFang_SC:Medium'] leading-[24px] text-[#008e32]">
            经沟通确认不关闭
          </span>
        </p>
        <p className="leading-[24px] mb-0">
          2. 点击底部“取消”：关闭弹窗，返回父级页面，不保存表单已选择的数据。
        </p>
        <p className="leading-[24px] mb-0">
          3. 点击跳过：关闭弹窗，进入提前还款后续流程。
        </p>
        <p className="leading-[24px] mb-0">
          4. 问卷为单选流程，每题只能选 1 项。
        </p>
        <p className="leading-[24px] mb-0">
          5. 选项固定展示 5 个槽位，不足 5 项时保留空白占位。
        </p>
        <p className="leading-[24px]">6. 流程仅支持向前，不提供返回上一题。</p>
      </div>
    </div>
  );
}
