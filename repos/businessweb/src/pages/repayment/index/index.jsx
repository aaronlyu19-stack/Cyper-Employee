// import confplus from '@/services/confplus';

import IndexV3 from '../indexV3';

function App() {
  // const [gray, setGary] = useState(false);
  // const [isLoading, setIsLoading] = useState(true);

  // useEffect(() => {
  //   const judgeGray = () => {
  //     // confplus控制走新老版本的UI
  //     confplus
  //       .get('repayment_ui_version')
  //       .then((res) => {
  //         console.log('repayment_ui_version config: ', res);
  //         const { data } = res;
  //         const { enableV4 = false } = data || {};
  //         setGary(enableV4);
  //       })
  //       .catch((err) => {
  //         console.log('getConfplus fail: ', err);
  //       })
  //       .finally(() => {
  //         setIsLoading(false);
  //       });
  //   };

  //   judgeGray();
  // }, []);

  // if (isLoading) {
  //   console.log('empty ele');
  //   return null;
  // }

  return <IndexV3 key="indexV3" enableV4 />;
}

export default App;
