import loadable from '@loadable/component';
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';

import { PreLoading, SafePage } from '@/components';
import ConfirmModal from '@/components/MessageBox';
import { EVENT_TYPE } from '@/constant';
import { SingletonPublish } from '@/designs';
import { trackWithPageName } from '@/lib';
import { ContextProvider } from '@/pages/dcp/lib/Context';
import { back, getUrlQueries, jump, useTrack } from '@/utils';

import { NavigationBar, PayBindingV2 } from '../components';
import {
  CACHE_KEY,
  COMPONENT_TYPE,
  EVENT_KEY,
  EVENT_KEY_V2,
} from './constants';
import { getFinancialCard, getLayout, popUpRecord } from './services';

const LazyComponent = loadable(() =>
  import('../../../components/LazyComponentV2/index'),
);
const RenderComponentByType = loadable(() =>
  import('../../../components/RenderComponentByTypeV2/index'),
);

const App = () => {
  const PAGE_NAME = '还享花主页';
  const pageWrapperCls = 'dcpHomeV2-page-wrapper';
  const pageBottomTipCls = 'dcpHomeV2-bottom-tips';

  const track = useTrack(PAGE_NAME);

  const childRef = useRef();

  const [dataSource, setDataSource] = useState({});
  const [isLayoutError, setIsLayoutError] = useState(false);

  const [layoutsCacheKey, setLayoutsCacheKey] = useState(null);
  const [renderCache, setRenderCache] = useState(false);

  const [financialCardDataLoading, setFinancialCardDataLoading] =
    useState(true);
  const [financialCardDataSource, setFinancialCardDataSource] = useState({});
  const [isMenu, setIsMenu] = useState();

  const [dataInfo, setDataInfo] = useState();
  const [supplementPopUp, setSupplementPopUp] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  /**
   * resetSettings
   * false: 默认值
   * true: 布局改变，重置components
   */
  const [resetSettings, setResetSettings] = useState(false);

  const [popList, setPopList] = useState({
    confirmPop: false,
    stagePop: false,
    enterPop: false,
    exitPop: false,
  });

  const { sh_bizParams = {} } = ShuheAPI.allParams();
  const layoutCode =
    sh_bizParams?.layoutCode || getUrlQueries(location.href)?.layoutCode;

  let layoutsCacheData = {};

  useEffect(() => {
    track({
      eventKey: EVENT_KEY_V2.PAGE_EXPOSURE,
      eventType: EVENT_TYPE.EXPLOSURE.val,
      behaviorName: '还享花主页_页面曝光',
    });

    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '还享花主页';
    }
    ShuheAPI.setPullDown(false);
    initPage();
    document.addEventListener('resume', () => commonInitPage(true), false);

    return () => {
      document.removeEventListener('resume', () => commonInitPage(true));
    };
  }, []);

  const initPage = () => {
    setRenderCache(false);
    commonInitPage();
  };

  const commonInitPage = (notFirst) => {
    updateResetSettings(false);
    setIsLayoutError(false);
    getCacheData();
    getFinancialCardData();
    getLayoutData(notFirst);
  };

  const getCacheData = () => {
    const uid = ShuheAPI.allParams().p_u || getUrlQueries(location.href).p_u;
    const financialCardCacheKey = `${CACHE_KEY.FINANCIAL_CARD}_${layoutCode}_${uid}`;
    const cacheKey = `${CACHE_KEY.LAYOUT_COMPONENTS}_${layoutCode}_${uid}`;
    setLayoutsCacheKey(cacheKey);

    if (!layoutsCacheData.version) {
      ShuheAPI.getStorage(cacheKey, (val) => {
        if (val) {
          layoutsCacheData = val;
          document.title = layoutsCacheData.title;
          setDataSource(val);
          setRenderCache(true);
        }
      });
    }

    if (Object.keys(financialCardDataSource).length === 0) {
      ShuheAPI.getStorage(financialCardCacheKey, (val) => {
        if (val) {
          setFinancialCardDataLoading(false);
          setFinancialCardDataSource(val);
        }
      });
    }
  };

  const getFinancialCardData = () => {
    const _uid = ShuheAPI.allParams().p_u || getUrlQueries(location.href).p_u;
    const financialCardCacheKey = `${CACHE_KEY.FINANCIAL_CARD}_${layoutCode}_${_uid}`;
    const { sh_bizParams: bizParams = {} } = ShuheAPI.allParams();
    const openAcctChannel =
      bizParams?.openAcctChannel ||
      getUrlQueries(location.href)?.openAcctChannel;
    getFinancialCard({ p_u: _uid, openAcctChannel })
      .then(({ data }) => {
        setFinancialCardDataLoading(false);
        setFinancialCardDataSource(data);
        ShuheAPI.setStorage(financialCardCacheKey, data);
        if (!sessionStorage.getItem('supplementPopUp-shown')) {
          setTimeout(() => {
            sessionStorage.setItem('supplementPopUp-shown', true);
            setSupplementPopUp(data.supplementPopUp);
            data.supplementPopUp &&
              popUpRecord({ pupUpType: 'SUPPLEMENT_POPUP' });
            const content = `身份证过期补件弹窗`;
            data.supplementPopUp &&
              trackWithPageName({
                pageTitle: dataSource?.title,
                pageData: dataSource,
                eventType: EVENT_TYPE.EXPLOSURE,
                eventKey: 'd020dd61-e8aa-42ef-985b-e28fffc6d611',
                content,
              });
          }, 1000);
        }
        const _data = {
          isTitle: data.jumpThirdButton.bottomTipMark,
          isMark: data.jumpThirdButton.bottomBtnMark,
          useNewProcess: data.useNewProcess,
          buttonData: data.jumpThirdButton,
        };
        setDataInfo(_data);
      })
      .catch(() => {
        setFinancialCardDataLoading(false);
      });
  };

  const getLayoutData = (notFirst) => {
    getLayout({ layoutCode })
      .then((resp) => {
        if (resp || resp.code === 0) {
          const data = resp.data || {};
          const newData = formatRelatedComponent(data);
          document.title = data.title || '';

          setDataSource(newData);
          if (layoutsCacheData.version !== newData.version) {
            updateResetSettings(true);
            layoutsCacheData = Object.assign({}, newData);

            // popup有频次控制，未拿到数据之前展示缓存popup会影响popup频次控制，所以popup不做缓存
            delete layoutsCacheData[
              COMPONENT_TYPE.FIXED_COMPONENT_TYPE_KEYS.POPUP_V2
            ];
            ShuheAPI.setStorage(layoutsCacheKey, layoutsCacheData);
          } else {
            updateComponentData();
          }
        } else {
          setIsLayoutError(true);
        }
        !notFirst &&
          trackWithPageName({
            pageTitle: dataSource?.title,
            pageData: dataSource,
            eventType: EVENT_TYPE.EXPLOSURE,
            eventKey: EVENT_KEY.PAGE_EXPOSURE,
          });
      })
      .catch(() => {
        setIsLayoutError(true);
        !notFirst &&
          trackWithPageName({
            pageTitle: dataSource?.title,
            pageData: dataSource,
            eventType: EVENT_TYPE.EXPLOSURE,
            eventKey: EVENT_KEY.PAGE_EXPOSURE,
          });
      });
  };

  const getFixedComponent = useMemo(() => {
    // 立即渲染组件 与layoutCode 同级
    return Object.values(COMPONENT_TYPE.FIXED_COMPONENT_TYPE_KEYS).reduce(
      (acc, key) => {
        const val =
          JSON.stringify(dataSource[key]) !== '{}' ? dataSource[key] : '';
        if (val) {
          acc.push(val);
        }
        return acc;
      },
      [],
    );
  }, [dataSource]);

  const formatRelatedComponent = (data) => {
    const { components = [] } = data;
    components.forEach((item, index) => {
      if (item.componentType === COMPONENT_TYPE.COMPONENT_TYPE_KEYS.TITLE_BAR) {
        const { componentRelation = {} } = item;
        const { rc = [], rl = '' } = componentRelation;

        rc.forEach((itm) => {
          const findIdx = components.findIndex(
            ({ componentOrder }) => componentOrder === parseInt(itm),
          );
          data.components[findIdx].relatedTitleBarComponentOrder =
            item?.componentOrder;
        });

        if (rl) {
          const spaceLineIdx = components.findIndex(
            ({ componentOrder }) => componentOrder === parseInt(rl),
          );
          if (spaceLineIdx >= 0) {
            // 标题栏组件记录下来自己所关联的间隔线组件的componentOrder
            data.components[index].relatedSpaceLineComponentOrder =
              parseInt(rl);

            // 间隔线组件记录下来关联自己的标题栏组件的componentOrder
            data.components[spaceLineIdx].rc = rc;
            data.components[spaceLineIdx].relatedTitleBarComponentOrder =
              item?.componentOrder;
          }
        }
      }
    });
    return data;
  };

  const handleComponentDataLoad = (key, data) => {
    const flag = Object.assign({}, dataSource);
    if (typeof key === 'number') {
      flag.components[key].componentData = data;
    } else {
      flag[key].componentData = data;
    }
    layoutsCacheData = flag;
    ShuheAPI.setStorage(layoutsCacheKey, flag);
  };

  const updateComponentData = () => {
    Object.keys(getFixedComponent).forEach(
      ({ componentType, componentOrder }) => {
        SingletonPublish.trigger(
          `refreshComponent-${componentType}${componentOrder}`,
        );
      },
    );

    childRef.current
      .getComponentList()
      .forEach(({ componentType, componentOrder }) => {
        SingletonPublish.trigger(
          `refreshComponent-${componentType}${componentOrder}`,
        );
      });
  };

  const onBack = useCallback(() => {
    track({
      eventKey: EVENT_KEY_V2.NAVIGATION_BACK_CLICK,
      eventType: EVENT_TYPE.CLICK.val,
      behaviorName: '后退_元素点击',
    });

    const result = SingletonPublish.trigger('back');
    if (result) {
      SingletonPublish.removeByKey('back');
    } else {
      ShuheAPI.interceptPageClose(false);
      back();

      const { isWeChat } = ShuheAPI.detectEnv();
      if (isWeChat) {
        // 微信公众号中，首页导航栏的返回按钮点击后，应该关闭当前页面
        window?.wx && window?.wx.closeWindow && window?.wx.closeWindow();
      }
    }
  }, []);

  const setMenuMore = () => {
    setIsMenu(false);
  };

  const setBackMenu = (flag) => {
    track({
      eventKey: EVENT_KEY_V2.NAVIGATION_ONLINE_CONSULT_CLICK,
      eventType: EVENT_TYPE.CLICK.val,
      behaviorName: '右上角入口_元素点击',
    });

    setIsMenu(flag);
  };

  const onWindowBack = () => {
    ShuheAPI.interceptPageClose(true);
    setPopList((prePopList) => {
      if (prePopList.confirmPop) {
        updatePopList(prePopList, { confirmPop: false });
      } else if (prePopList.stagePop) {
        updatePopList(prePopList, { stagePop: false });
      } else if (prePopList.enterPop) {
        updatePopList(prePopList, { enterPop: false });
      } else if (prePopList.exitPop) {
        updatePopList(prePopList, { exitPop: false });
      } else {
        onBack();
      }
      return prePopList;
    });
  };

  const updatePopList = (data, item) => {
    const flag = Object.assign({}, data, item);
    setPopList(flag);
  };

  const updateResetSettings = (val) => {
    setResetSettings(val);
  };

  const { title = '还享花', NAVIGATION_BAR = {}, components = [] } = dataSource;

  const { dcpHomeFastEntrance = [] } = financialCardDataSource || {};

  const clickChannel = (obj) => {
    console.log(obj);
  };

  const getConfirmMadalInfo = () => {
    return {
      content: supplementPopUp?.title,
      maskClosable: true,
      btnList: [
        {
          type: 'default',
          text: supplementPopUp?.negativeButton?.buttonDesc,
          onClick: () => {
            setSupplementPopUp(null);
            const content = `身份证过期补件弹窗_${supplementPopUp?.negativeButton?.buttonDesc}`;
            trackWithPageName({
              pageTitle: dataSource?.title,
              pageData: dataSource,
              eventType: EVENT_TYPE.CLICK,
              eventKey: 'b0ba0831-5597-4ac5-8238-b47de029f3b6',
              content,
            });
          },
        },
        {
          type: 'primary',
          text: supplementPopUp?.positiveButton?.buttonDesc,
          onClick: () => {
            if (submitting || !supplementPopUp?.positiveButton?.url) return;
            const content = `身份证过期补件弹窗_${supplementPopUp?.positiveButton?.buttonDesc}`;
            trackWithPageName({
              pageTitle: dataSource?.title,
              pageData: dataSource,
              eventType: EVENT_TYPE.CLICK,
              eventKey: 'b0ba0831-5597-4ac5-8238-b47de029f3b6',
              content,
            });
            setSubmitting(true);
            setTimeout(() => {
              setSubmitting(false);
            }, 3000);
            jump(supplementPopUp?.positiveButton.url);
            setSupplementPopUp(null);
          },
        },
      ],
    };
  };

  const renderSagePageView = () => <SafePage onReload={initPage} />;

  const renderMainPageView = () => (
    <div className={pageWrapperCls}>
      {components.length > 0 && (
        <LazyComponent
          ref={childRef}
          resetSettings={resetSettings}
          dataSource={components}
          updateCacheData={handleComponentDataLoad}
        />
      )}
      {getFixedComponent.map((itm) => (
        <RenderComponentByType
          key={itm.componentOrder}
          dataSource={itm}
          updateCacheData={handleComponentDataLoad}
        />
      ))}
      {Object.keys(dataSource).length > 0 && (
        <div className={pageBottomTipCls}>— 还享花 | 全场景信用支付 —</div>
      )}
    </div>
  );

  const dynamicRenderView = () => {
    const isErrorPageView = !renderCache && isLayoutError;
    return isErrorPageView ? renderSagePageView() : renderMainPageView();
  };

  return (
    <ContextProvider
      value={{
        LAYOUTS: dataSource,
        cardDataSource: financialCardDataSource,
        popList,
        updatePopList,
        pageName: PAGE_NAME,
      }}
    >
      {!financialCardDataLoading ? (
        <>
          {!device.weWebview && (
            <NavigationBar
              componentDataSource={NAVIGATION_BAR}
              pageName={title}
              onBack={onBack}
              onWindowBack={onWindowBack}
              itemsData={dcpHomeFastEntrance}
              isMenu={isMenu}
              backMenu={setBackMenu}
            />
          )}
          <div onClick={setMenuMore}>{dynamicRenderView()}</div>
          {dataInfo && (
            <PayBindingV2 dataInfo={dataInfo} clickChannel={clickChannel} />
          )}
          {supplementPopUp && (
            <ConfirmModal visible {...getConfirmMadalInfo()} />
          )}
        </>
      ) : (
        <>
          {!device.weWebview && (
            <NavigationBar
              flag={false}
              componentDataSource={NAVIGATION_BAR}
              pageName={title}
              onBack={onBack}
              onWindowBack={onWindowBack}
              itemsData={dcpHomeFastEntrance}
            />
          )}
          <PreLoading />
        </>
      )}
    </ContextProvider>
  );
};

export default App;
