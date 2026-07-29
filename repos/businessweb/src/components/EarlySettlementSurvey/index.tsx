import { useMemoizedFn } from '@shuhecomp/hooks';
import { Dialog } from '@shuhecomp/mobile-plus';
import { Toast } from '@shuhecomp/polyfill-js';
import clsx from 'clsx';
import React, { useEffect, useRef, useState } from 'react';

import { useLockBodyScroll } from '@/hooks/useLockBodyScroll';

import { SurveyFooter } from './components/SurveyFooter';
import { SurveyHeader } from './components/SurveyHeader';
import { SurveyQuestionCard } from './components/SurveyQuestionCard';
import { SurveyText } from './constants';
import { useSurveyAnswerState } from './hooks/useSurveyAnswerState';
import { useSurveyNavigation } from './hooks/useSurveyNavigation';
import { useSurveyStateReset } from './hooks/useSurveyStateReset';
import styles from './index.less';
import type { EarlySettlementSurveyProps } from './types';

const clamp = (value: number, min: number, max: number) => {
  return Math.min(Math.max(value, min), max);
};

const getElementMarginBottom = (element?: HTMLElement | null) => {
  if (!element) {
    return 0;
  }

  const marginBottom = Number.parseFloat(
    window.getComputedStyle(element).marginBottom,
  );
  return Number.isFinite(marginBottom) ? marginBottom : 0;
};

export const EarlySettlementSurvey: React.FC<EarlySettlementSurveyProps> = ({
  visible,
  survey,
  onCancel,
  onSkip,
  onNext,
  onSubmit,
}) => {
  const questions = survey.questions || [];
  const { answers, getSelectedOptionId, selectOption, resetAnswers } =
    useSurveyAnswerState();
  const {
    current,
    total,
    currentQuestion,
    isLastQuestion,
    goNext,
    resetNavigation,
  } = useSurveyNavigation({ questions });

  useSurveyStateReset({
    visible,
    surveyId: survey.surveyId,
    resetNavigation,
    resetAnswers,
  });
  useLockBodyScroll(visible);

  const selectedOptionId = currentQuestion
    ? getSelectedOptionId(currentQuestion.questionId)
    : undefined;

  const selectedAnswer = currentQuestion
    ? answers.find((answer) => answer.questionId === currentQuestion.questionId)
    : undefined;

  const cardWrapperRef = useRef<HTMLDivElement>(null);
  const questionCardRef = useRef<HTMLDivElement>(null);
  const thumbRef = useRef<HTMLDivElement>(null);
  const [showScrollIndicator, setShowScrollIndicator] = useState(false);
  const [scrollThumbOffset, setScrollThumbOffset] = useState(0);

  const updateScrollIndicator = useMemoizedFn(() => {
    const scrollElement = cardWrapperRef.current;
    if (!scrollElement) {
      setShowScrollIndicator(false);
      setScrollThumbOffset(0);
      return;
    }

    const thumbHeight = thumbRef.current?.clientHeight || 63;

    const scrollElementHeight = scrollElement.clientHeight;
    const cardMarginBottom = getElementMarginBottom(questionCardRef.current);

    const maxScrollTop = scrollElement.scrollHeight - scrollElementHeight;
    // 滑块底部对齐题目卡片底部，避免进入卡片 margin-bottom 留白区。
    const maxThumbOffset = Math.max(
      scrollElementHeight - thumbHeight - cardMarginBottom,
      0,
    );
    const boundedScrollTop = clamp(scrollElement.scrollTop, 0, maxScrollTop);
    setShowScrollIndicator(maxScrollTop > 0);
    setScrollThumbOffset(
      maxScrollTop > 0
        ? clamp(
            (boundedScrollTop / maxScrollTop) * maxThumbOffset,
            0,
            maxThumbOffset,
          )
        : 0,
    );
  });

  useEffect(() => {
    if (!visible) {
      setShowScrollIndicator(false);
      setScrollThumbOffset(0);
      return;
    }

    const scrollElement = cardWrapperRef.current;
    if (!scrollElement) {
      setShowScrollIndicator(false);
      setScrollThumbOffset(0);
      return;
    }

    // 切换题目时固定从顶部开始，避免上一题滚动位置带到下一题导致滚动条抖动或错位
    scrollElement.scrollTop = 0;
    setScrollThumbOffset(0);

    const frameId = window.requestAnimationFrame(() => {
      updateScrollIndicator();
    });

    return () => {
      window.cancelAnimationFrame(frameId);
    };
  }, [visible, currentQuestion?.questionId, updateScrollIndicator]);

  const handleSkip = useMemoizedFn(() => {
    onSkip(currentQuestion?.questionId);
  });

  const handleNext = useMemoizedFn(() => {
    if (!currentQuestion) {
      return;
    }

    if (!selectedAnswer) {
      Toast.info(SurveyText.ANSWER_REQUIRED);
      return;
    }

    const nextQuestion = questions[current];
    if (!nextQuestion) {
      return;
    }

    onNext({
      surveyId: survey.surveyId,
      fromQuestionId: currentQuestion.questionId,
      toQuestionId: nextQuestion.questionId,
      selectedOptionId: selectedAnswer.optionId,
      question_title: currentQuestion.title,
      selected_option_label: selectedAnswer.optionLabel,
    });
    goNext();
  });

  const handleSubmit = useMemoizedFn(() => {
    if (!selectedAnswer) {
      Toast.info(SurveyText.ANSWER_REQUIRED);
      return;
    }
    onSubmit(answers);
  });

  return (
    <Dialog
      visible={visible}
      dialogClassName={clsx(styles.modalContainer)}
      dialogWrapClassName={clsx(styles.modalWrap)}
      dialogBodyClassName={clsx(styles.modalBody)}
      dialogAnimation="bottom-slide"
      maskAnimation="fade"
    >
      <div
        className={styles.surveyWrapper}
        data-testid="early-settlement-survey"
      >
        <SurveyHeader
          title={survey.title || SurveyText.DEFAULT_TITLE}
          description={survey.description || SurveyText.DEFAULT_DESCRIPTION}
          skipText={SurveyText.SKIP}
          onSkip={handleSkip}
        />
        {currentQuestion ? (
          <div
            className={styles.cardWrapper}
            ref={cardWrapperRef}
            onScroll={updateScrollIndicator}
            data-testid="early-settlement-survey-card-wrapper"
          >
            <SurveyQuestionCard
              cardRef={questionCardRef}
              question={currentQuestion}
              current={current}
              total={total}
              selectedOptionId={selectedOptionId}
              onSelectOption={(option) => selectOption(currentQuestion, option)}
            />
          </div>
        ) : null}
        {showScrollIndicator ? (
          <div
            className={styles.scrollIndicatorTrack}
            data-testid="early-settlement-survey-scroll-indicator"
          >
            <div
              ref={thumbRef}
              className={styles.scrollIndicatorThumb}
              data-testid="early-settlement-survey-scroll-thumb"
              style={{ transform: `translateY(${scrollThumbOffset}px)` }}
            />
          </div>
        ) : null}
        <SurveyFooter
          isLastQuestion={isLastQuestion}
          cancelText={SurveyText.CANCEL}
          nextText={SurveyText.NEXT}
          submitText={SurveyText.SUBMIT}
          onCancel={onCancel}
          onNext={handleNext}
          onSubmit={handleSubmit}
        />
      </div>
    </Dialog>
  );
};
