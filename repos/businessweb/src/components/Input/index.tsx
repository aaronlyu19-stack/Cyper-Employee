import { useMemoizedFn } from '@shuhecomp/hooks';
import {
  forwardRef,
  InputHTMLAttributes,
  useImperativeHandle,
  useMemo,
  useRef,
  useState,
} from 'react';

import { scrollNodeToView } from '@/utils';

import styles from './index.less';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  lineBottom?: boolean;
}
const Input = forwardRef((props: InputProps, ref) => {
  const { onClick, required, onFocus, lineBottom, ...remainProps } = props;
  const { label, value, disabled, placeholder } = remainProps;
  const [validateResult, setValidateResult] = useState(true);
  const iptRef = useRef<HTMLInputElement>(null);

  useImperativeHandle(ref, () => ({
    onValidate,
    onFocus: autoFocus,
  }));

  const autoFocus = useMemoizedFn(() => {
    iptRef.current?.focus();
    scrollNodeToView(iptRef.current);
  });

  const onValidate = () =>
    new Promise((resolve) => {
      if (!required) {
        setValidateResult(true);
        resolve(true);
        return;
      }
      if (value) {
        setValidateResult(true);
        resolve(true);
        return;
      }
      setValidateResult(false);
      resolve(false);
    });

  const valueCls = useMemo(() => {
    const classNames: string[] = [];
    classNames.push(styles.placeholder);
    !validateResult && classNames.push(styles.err);
    !!value && classNames.push(styles.value);
    return classNames.join(' ');
  }, [value, validateResult]);

  const handleFocus = (e) => {
    setValidateResult(true);
    onFocus && onFocus(e);
  };

  return (
    <div className={`${styles.row} ${lineBottom ? styles.line : ''}`}>
      <label className={styles.label}>{label}</label>
      {disabled ? (
        <div {...props} className={valueCls}>
          {value || placeholder}
        </div>
      ) : (
        <input
          {...remainProps}
          className={valueCls}
          onFocus={handleFocus}
          ref={iptRef}
        />
      )}
    </div>
  );
});

export default Input;
