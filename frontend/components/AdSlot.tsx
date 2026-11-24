'use client';

import React, { useEffect, useState, useRef } from 'react';
import { useProStatus } from '@/lib/billing';
import { Volume2, VolumeX, Sparkles, X, Clock, Loader2 } from 'lucide-react';

interface AdData {
  id: string;
  name: string;
  type: 'banner' | 'code' | 'script' | 'text' | 'html' | 'video';
  image_url?: string;
  video_url?: string;
  target_url?: string;
  title?: string;
  headline?: string;
  description?: string;
  button_text?: string;
  content?: string;
  code_snippet?: string;
  show_sponsored_badge?: boolean;
  device_target?: string;
  status: string;
  display_format?: 'standard' | 'popup_modal' | 'fullscreen_overlay' | 'slide_in' | 'floating_bar';
  trigger_type?: 'immediate' | 'time_delay' | 'scroll_depth' | 'exit_intent';
  trigger_value?: number;
  auto_close_seconds?: number;
  close_delay_seconds?: number;
  show_close_button?: boolean;
  plan_id?: string;
  plan_discount_pct?: number;
  plan_badge_text?: string;
  plan_cta_action?: string;
  plan_details?: any;
}

interface AdSlotProps {
  placement?: string;
  className?: string;
}

export default function AdSlot({ placement = 'cashflow_dashboard', className = '' }: AdSlotProps) {
  const { isPro } = useProStatus();
  const [ad, setAd] = useState<AdData | null>(null);
  const [isDismissed, setIsDismissed] = useState(false);
  const [triggered, setTriggered] = useState(false);
  const [closeSecondsLeft, setCloseSecondsLeft] = useState(0);
  const [autoCloseSecondsLeft, setAutoCloseSecondsLeft] = useState(0);
  const [totalDuration, setTotalDuration] = useState(0);
  const containerRef = useRef<HTMLDivElement>(null);
  const videoRef = useRef<HTMLVideoElement>(null);
  const [isMuted, setIsMuted] = useState(true);

  useEffect(() => {
    // Pro & Rewarded Pass users never see ads
    if (isPro) {
      setAd(null);
      return;
    }

    const adServerUrl = process.env.NEXT_PUBLIC_AD_SERVER_URL?.trim();
    if (!adServerUrl) return;

    let isMounted = true;

    fetch(`${adServerUrl.replace(/\/$/, '')}/api/v1/ads/public/${encodeURIComponent(placement)}`)
      .then((res) => {
        if (!res.ok) return null;
        return res.json();
      })
      .then((data) => {
        if (isMounted && data && (data.id || data.type)) {
          setAd(data);

          // Handle Trigger
          const trigType = data.trigger_type || 'immediate';
          const trigVal = Number(data.trigger_value) || 0;

          if (trigType === 'immediate') {
            setTriggered(true);
          } else if (trigType === 'time_delay') {
            setTimeout(() => {
              if (isMounted) setTriggered(true);
            }, Math.max(trigVal, 1) * 1000);
          } else {
            setTriggered(true);
          }

          const isFullPage = data.display_format === 'fullscreen_overlay' || data.display_format === 'popup_modal';

          // Close delay countdown (skip lock)
          if (data.close_delay_seconds && data.close_delay_seconds > 0) {
            setCloseSecondsLeft(data.close_delay_seconds);
          }

          // Auto close timer & duration for top loader
          if (data.auto_close_seconds && data.auto_close_seconds > 0) {
            setAutoCloseSecondsLeft(data.auto_close_seconds);
            setTotalDuration(data.auto_close_seconds);
          } else if (isFullPage) {
            // Default 6s auto close timer for full page ads so user always sees the progress loader above
            setAutoCloseSecondsLeft(6);
            setTotalDuration(6);
          }
        }
      })
      .catch(() => {
        // Silently ignore if no ads available or backend unreachable
      });

    return () => {
      isMounted = false;
    };
  }, [placement, isPro]);

  // Keyboard Escape listener to dismiss full page ad
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && ad && (ad.display_format === 'fullscreen_overlay' || ad.display_format === 'popup_modal')) {
        if (closeSecondsLeft <= 0) {
          setIsDismissed(true);
        }
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [ad, closeSecondsLeft]);

  // Handle countdown tickers
  useEffect(() => {
    if (!triggered) return;

    if (closeSecondsLeft > 0) {
      const timer = setInterval(() => {
        setCloseSecondsLeft((prev) => (prev <= 1 ? 0 : prev - 1));
      }, 1000);
      return () => clearInterval(timer);
    }
  }, [triggered, closeSecondsLeft]);

  useEffect(() => {
    if (!triggered) return;

    if (autoCloseSecondsLeft > 0) {
      const timer = setInterval(() => {
        setAutoCloseSecondsLeft((prev) => {
          if (prev <= 1) {
            setIsDismissed(true);
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
      return () => clearInterval(timer);
    }
  }, [triggered, autoCloseSecondsLeft]);

  // Execute scripts if ad type is script / code / AdSense
  useEffect(() => {
    if (!ad || (ad.type !== 'script' && ad.type !== 'code') || !containerRef.current) return;

    const container = containerRef.current;
    const rawSnippet = ad.code_snippet || ad.content || '';
    if (!rawSnippet) return;

    container.innerHTML = '';
    const tempDiv = document.createElement('div');
    tempDiv.innerHTML = rawSnippet;

    Array.from(tempDiv.childNodes).forEach((node) => {
      if (node.nodeName !== 'SCRIPT') {
        container.appendChild(node.cloneNode(true));
      }
    });

    const scripts = tempDiv.getElementsByTagName('script');
    Array.from(scripts).forEach((oldScript) => {
      const newScript = document.createElement('script');
      Array.from(oldScript.attributes).forEach((attr) => {
        newScript.setAttribute(attr.name, attr.value);
      });
      newScript.textContent = oldScript.textContent;
      container.appendChild(newScript);
    });

    // Check if adsbygoogle needs initialization
    if (typeof window !== 'undefined' && (window as any).adsbygoogle) {
      try {
        ((window as any).adsbygoogle = (window as any).adsbygoogle || []).push({});
      } catch (e) {
        // Ignore adsbygoogle push error
      }
    }
  }, [ad]);

  if (!ad || isDismissed || !triggered) return null;

  // Client-side device target verification (screen width + UA)
  if (typeof window !== 'undefined' && ad.device_target && ad.device_target !== 'all') {
    const isMobileScreen = window.innerWidth < 768;
    const isMobileUA = /mobile|android|iphone|ipad|tablet/i.test(navigator.userAgent);
    const isMobile = isMobileScreen || isMobileUA;

    if (ad.device_target === 'mobile' && !isMobile) {
      return null;
    }
    if (ad.device_target === 'desktop' && isMobile) {
      return null;
    }
  }

  const handleAdClick = () => {
    const adServerUrl = process.env.NEXT_PUBLIC_AD_SERVER_URL?.trim();
    if (!ad.id || !adServerUrl) return;
    const apiUrl = adServerUrl.replace(/\/$/, '');
    try {
      if (typeof navigator !== 'undefined' && navigator.sendBeacon) {
        navigator.sendBeacon(`${apiUrl}/api/v1/ads/public/${ad.id}/click`);
      } else {
        fetch(`${apiUrl}/api/v1/ads/public/${ad.id}/click`, { method: 'POST', mode: 'no-cors' });
      }
    } catch (e) {
      // Ignore click beacon failure
    }
  };

  const showCloseBtn = ad.show_close_button !== false;
  const isModalOrOverlay = ad.display_format === 'popup_modal' || ad.display_format === 'fullscreen_overlay';

  const renderContent = () => (
    <>
      {ad.show_sponsored_badge !== false && (
        <div className="flex items-center justify-between px-1 mb-2">
          <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded bg-amber-100 text-amber-800 dark:bg-amber-950/80 dark:text-amber-300">
            Sponsored • Ad
          </span>
          {showCloseBtn && !isModalOrOverlay && (
            <button
              onClick={() => setIsDismissed(true)}
              disabled={closeSecondsLeft > 0}
              className="text-slate-400 hover:text-slate-600 dark:hover:text-slate-300 text-xs px-1 cursor-pointer"
              title={closeSecondsLeft > 0 ? `Wait ${closeSecondsLeft}s` : 'Dismiss ad'}
            >
              {closeSecondsLeft > 0 ? `${closeSecondsLeft}s` : '✕'}
            </button>
          )}
        </div>
      )}

      {/* Video Advertisement */}
      {ad.type === 'video' && (ad.video_url || ad.image_url) ? (
        <div className="relative overflow-hidden rounded-xl border border-slate-200 dark:border-slate-800 bg-black group text-left">
          <div className="relative aspect-video w-full overflow-hidden bg-slate-950 flex items-center justify-center">
            <video
              ref={videoRef}
              src={ad.video_url || ad.image_url}
              poster={ad.image_url}
              autoPlay
              muted={isMuted}
              loop
              playsInline
              className={`w-full h-full object-cover ${isModalOrOverlay ? 'max-h-[55vh]' : 'max-h-[220px]'}`}
            />
            {/* Top gradient badge */}
            <div className="absolute top-2.5 left-2.5 z-20 flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-black/60 backdrop-blur-md text-[10px] font-bold text-white uppercase tracking-wider">
              <span className="w-1.5 h-1.5 rounded-full bg-red-500 animate-pulse" />
              <span>Video Ad</span>
            </div>

            {/* Mute/Unmute */}
            <button
              type="button"
              onClick={(e) => {
                e.stopPropagation();
                e.preventDefault();
                const nextMuted = !isMuted;
                setIsMuted(nextMuted);
                if (videoRef.current) {
                  videoRef.current.muted = nextMuted;
                }
              }}
              className="absolute bottom-2.5 right-2.5 z-20 p-1.5 rounded-lg bg-black/60 hover:bg-black/80 text-white backdrop-blur-md cursor-pointer transition-all"
              title={isMuted ? 'Click to Unmute' : 'Click to Mute'}
            >
              {isMuted ? (
                <VolumeX className="w-3.5 h-3.5 text-slate-300" />
              ) : (
                <Volume2 className="w-3.5 h-3.5 text-emerald-400" />
              )}
            </button>
          </div>

          <div className="p-3 bg-white dark:bg-slate-900 border-t border-slate-100 dark:border-slate-800 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
            <div className="min-w-0 flex-1">
              <div className="flex items-center gap-1.5 flex-wrap">
                {(ad.headline || ad.title || ad.name) && (
                  <h4 className="text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100 truncate">
                    {ad.headline || ad.title || ad.name}
                  </h4>
                )}
                {ad.plan_badge_text && (
                  <span className="text-[9px] font-bold uppercase tracking-wider px-1.5 py-0.5 rounded-full bg-indigo-100 text-indigo-700 dark:bg-indigo-950 dark:text-indigo-300">
                    {ad.plan_badge_text}
                  </span>
                )}
                {Number(ad.plan_discount_pct) > 0 && (
                  <span className="text-[9px] font-bold uppercase tracking-wider px-1.5 py-0.5 rounded-full bg-emerald-100 text-emerald-700 dark:bg-emerald-950 dark:text-emerald-300">
                    Save {ad.plan_discount_pct}%
                  </span>
                )}
              </div>
              {ad.description && (
                <p className="mt-1 text-[11px] text-slate-500 dark:text-slate-400 line-clamp-2">
                  {ad.description}
                </p>
              )}
            </div>

            {ad.target_url && (
              <a
                href={ad.target_url}
                target="_blank"
                rel="noopener noreferrer"
                onClick={handleAdClick}
                className="shrink-0 px-3.5 py-1.5 rounded-xl text-xs font-bold text-white bg-indigo-600 hover:bg-indigo-700 shadow-xs cursor-pointer flex items-center gap-1"
              >
                {ad.plan_id ? <Sparkles className="w-3 h-3" /> : null}
                <span>{ad.button_text || (ad.plan_id ? 'Upgrade Now' : 'Learn More ↗')}</span>
              </a>
            )}
          </div>
        </div>
      ) : ad.type === 'banner' && ad.image_url ? (
        <a
          href={ad.target_url || '#'}
          target="_blank"
          rel="noopener noreferrer"
          onClick={handleAdClick}
          className="block group"
        >
          <img
            src={ad.image_url}
            alt={ad.title || ad.headline || 'Advertisement'}
            className={`w-full object-cover rounded-lg group-hover:opacity-95 transition-opacity ${
              isModalOrOverlay ? 'max-h-[55vh]' : 'max-h-[160px]'
            }`}
          />
          {(ad.title || ad.headline) && (
            <p className="mt-2 text-xs sm:text-sm font-bold text-slate-800 dark:text-slate-200 truncate">
              {ad.headline || ad.title}
            </p>
          )}
          {ad.description && (
            <p className="mt-1 text-[11px] sm:text-xs text-slate-500 dark:text-slate-400 line-clamp-2">
              {ad.description}
            </p>
          )}
        </a>
      ) : ad.type === 'code' || ad.type === 'script' ? (
        <div
          ref={containerRef}
          onClick={handleAdClick}
          className="min-h-[50px] flex items-center justify-center overflow-auto"
        />
      ) : ad.type === 'text' ? (
        ad.plan_details || ad.plan_id ? (
          <div className="p-4 rounded-xl border border-indigo-200 dark:border-indigo-800 bg-gradient-to-r from-indigo-50/80 via-white to-purple-50/60 dark:from-slate-900 dark:to-indigo-950/40 text-left">
            <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
              <div className="min-w-0 flex-1">
                <div className="flex items-center gap-2 flex-wrap mb-1">
                  <span className="inline-flex items-center gap-1 text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-full bg-indigo-600 text-white">
                    <Sparkles className="w-3 h-3 text-indigo-200" />
                    <span>{ad.plan_badge_text || 'Recommended Upgrade'}</span>
                  </span>
                  {Number(ad.plan_discount_pct) > 0 && (
                    <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300">
                      Save {ad.plan_discount_pct}%
                    </span>
                  )}
                </div>
                <h4 className="text-sm font-bold text-slate-900 dark:text-slate-100">
                  {ad.headline || ad.name}
                </h4>
                {ad.description && (
                  <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 line-clamp-2">
                    {ad.description}
                  </p>
                )}
              </div>
              <div className="shrink-0 flex items-center gap-2.5">
                {ad.plan_details && (
                  <div className="text-right">
                    <span className="text-sm font-black text-indigo-600 dark:text-indigo-400">
                      $
                      {Number(ad.plan_discount_pct) > 0
                        ? (
                            (parseFloat(ad.plan_details.price_monthly || ad.plan_details.price) || 0) *
                            (1 - (Number(ad.plan_discount_pct) || 0) / 100)
                          ).toFixed(2)
                        : (parseFloat(ad.plan_details.price_monthly || ad.plan_details.price) || 0).toFixed(2)}
                    </span>
                    <span className="text-[10px] text-slate-400 font-medium">/mo</span>
                  </div>
                )}
                {ad.target_url && (
                  <a
                    href={ad.target_url}
                    target="_blank"
                    rel="noopener noreferrer"
                    onClick={handleAdClick}
                    className="px-3.5 py-1.5 rounded-xl text-xs font-bold text-white bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700 shadow-xs cursor-pointer flex items-center gap-1"
                  >
                    <span>{ad.button_text || 'Upgrade Now'}</span>
                  </a>
                )}
              </div>
            </div>
          </div>
        ) : (
          <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 text-left p-3">
            <div>
              <h4 className="text-sm font-bold text-slate-800 dark:text-slate-100">{ad.headline || ad.name}</h4>
              {ad.description && <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{ad.description}</p>}
            </div>
            {ad.target_url && (
              <a
                href={ad.target_url}
                target="_blank"
                rel="noopener noreferrer"
                onClick={handleAdClick}
                className="shrink-0 px-4 py-2 rounded-xl text-xs font-bold text-white bg-indigo-600 hover:bg-indigo-700 shadow-xs"
              >
                {ad.button_text || 'Learn More ↗'}
              </a>
            )}
          </div>
        )
      ) : (
        <div
          onClick={handleAdClick}
          className="text-left overflow-auto"
          dangerouslySetInnerHTML={{ __html: ad.content || '' }}
        />
      )}
    </>
  );

  // 1. POPUP MODAL FORMAT
  if (ad.display_format === 'popup_modal') {
    const duration = totalDuration || Number(ad.auto_close_seconds) || (autoCloseSecondsLeft > 0 ? autoCloseSecondsLeft : 6);
    const currentCountdown = autoCloseSecondsLeft > 0 ? autoCloseSecondsLeft : closeSecondsLeft;
    const progressPct = duration > 0
      ? Math.max(0, Math.min(100, ((duration - (autoCloseSecondsLeft > 0 ? autoCloseSecondsLeft : 0)) / duration) * 100))
      : 100;

    return (
      <div
        className="fixed inset-0 z-[9999] flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs"
        onClick={(e) => {
          if (e.target === e.currentTarget && closeSecondsLeft <= 0) {
            setIsDismissed(true);
          }
        }}
      >
        <div className="relative w-full max-w-lg bg-white dark:bg-slate-900 rounded-2xl shadow-2xl border border-slate-200 dark:border-slate-800 p-6 overflow-hidden text-center">
          {/* Top Progress Bar Loader showing remaining time */}
          <div className="absolute top-0 left-0 right-0 h-1.5 bg-slate-100 dark:bg-slate-800">
            <div
              className="h-full bg-gradient-to-r from-emerald-500 via-indigo-500 to-pink-500 transition-all duration-1000 ease-linear shadow-xs"
              style={{ width: `${progressPct}%` }}
            />
          </div>

          {/* Modal Header Control Bar with Countdown & Distinct Close Icon */}
          <div className="absolute top-3 right-3 flex items-center gap-2 z-20">
            {currentCountdown > 0 && (
              <span className="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-indigo-50 dark:bg-indigo-950/70 border border-indigo-200 dark:border-indigo-800 text-[11px] font-mono font-bold text-indigo-700 dark:text-indigo-300 shadow-xs">
                <Clock className="w-3 h-3 text-indigo-500 animate-pulse" />
                <span>{currentCountdown}s</span>
              </span>
            )}
            {showCloseBtn && (
              <button
                type="button"
                onClick={() => setIsDismissed(true)}
                disabled={closeSecondsLeft > 0}
                className={`p-2 rounded-full transition-all cursor-pointer border ${
                  closeSecondsLeft > 0
                    ? 'bg-slate-100 dark:bg-slate-800 border-slate-300 dark:border-slate-700 text-slate-400 cursor-not-allowed text-xs font-bold px-2.5'
                    : 'bg-slate-100 hover:bg-slate-200 dark:bg-slate-800 dark:hover:bg-slate-700 text-slate-800 dark:text-slate-100 border-slate-300 dark:border-slate-700 shadow-md hover:scale-105 active:scale-95'
                }`}
                title={closeSecondsLeft > 0 ? `Please wait ${closeSecondsLeft}s` : 'Close advertisement'}
              >
                {closeSecondsLeft > 0 ? `Wait ${closeSecondsLeft}s` : <X className="w-4 h-4 stroke-[2.5]" />}
              </button>
            )}
          </div>
          {renderContent()}
        </div>
      </div>
    );
  }

  // 2. FULLSCREEN OVERLAY FORMAT
  if (ad.display_format === 'fullscreen_overlay') {
    const duration = totalDuration || Number(ad.auto_close_seconds) || (autoCloseSecondsLeft > 0 ? autoCloseSecondsLeft : 6);
    const currentCountdown = autoCloseSecondsLeft > 0 ? autoCloseSecondsLeft : closeSecondsLeft;
    const progressPct = duration > 0
      ? Math.max(0, Math.min(100, ((duration - (autoCloseSecondsLeft > 0 ? autoCloseSecondsLeft : 0)) / duration) * 100))
      : 100;

    return (
      <div
        className="fixed inset-0 z-[999999] flex flex-col items-center justify-center p-4 sm:p-6 bg-slate-950/95 backdrop-blur-md select-none overflow-y-auto"
        onClick={(e) => {
          if (e.target === e.currentTarget && closeSecondsLeft <= 0) {
            setIsDismissed(true);
          }
        }}
      >
        {/* Top Progress Bar Loader indicating time duration */}
        <div className="fixed top-0 left-0 right-0 h-1.5 bg-white/10 z-[1000001]">
          <div
            className="h-full bg-gradient-to-r from-emerald-500 via-indigo-500 to-pink-500 transition-all duration-1000 ease-linear shadow-[0_0_12px_rgba(99,102,241,0.8)]"
            style={{ width: `${progressPct}%` }}
          />
        </div>

        {/* Floating Top Control Bar with safe-area padding for notch/status bar */}
        <div
          className="fixed left-4 right-4 z-[1000000] flex items-center justify-between pointer-events-auto"
          style={{
            top: 'calc(max(env(safe-area-inset-top, 0px), 16px) + 8px)',
          }}
        >
          {/* Timer Loader Badge */}
          {currentCountdown > 0 ? (
            <div className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-black/70 border border-white/20 text-white shadow-xl backdrop-blur-md">
              <span className="relative flex h-2 w-2">
                <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-indigo-400 opacity-75"></span>
                <span className="relative inline-flex rounded-full h-2 w-2 bg-indigo-500"></span>
              </span>
              <Clock className="w-3.5 h-3.5 text-indigo-400" />
              <span className="text-xs font-mono font-bold text-slate-200">
                {closeSecondsLeft > 0 ? `Skip in ${closeSecondsLeft}s` : `Closes in ${autoCloseSecondsLeft}s`}
              </span>
            </div>
          ) : <div />}

          {/* Prominent High-Contrast Close / Skip Button */}
          {showCloseBtn && (
            <button
              type="button"
              onClick={() => setIsDismissed(true)}
              disabled={closeSecondsLeft > 0}
              className={`flex items-center gap-2 px-4 py-2 rounded-full font-bold text-xs tracking-wide shadow-2xl transition-all duration-150 cursor-pointer ${
                closeSecondsLeft > 0
                  ? 'bg-black/70 border border-white/20 text-slate-300 cursor-not-allowed opacity-80'
                  : 'bg-white hover:bg-slate-100 text-slate-900 border border-slate-200 hover:scale-105 active:scale-95 shadow-[0_4px_20px_rgba(255,255,255,0.35)]'
              }`}
              title={closeSecondsLeft > 0 ? `Wait ${closeSecondsLeft}s to close` : 'Close advertisement'}
            >
              {closeSecondsLeft > 0 ? (
                <>
                  <Loader2 className="w-3.5 h-3.5 text-slate-400 animate-spin" />
                  <span>Wait {closeSecondsLeft}s</span>
                </>
              ) : (
                <>
                  <span>Close</span>
                  <div className="w-4 h-4 rounded-full bg-slate-900 text-white flex items-center justify-center">
                    <X className="w-3 h-3 stroke-[3]" />
                  </div>
                </>
              )}
            </button>
          )}
        </div>

        {/* Modal / Card Container with its own close button */}
        <div className="relative w-full max-w-2xl bg-white dark:bg-slate-900 rounded-3xl p-6 sm:p-8 shadow-2xl border border-white/10 text-center max-h-[85vh] overflow-y-auto my-auto">
          {showCloseBtn && closeSecondsLeft <= 0 && (
            <button
              type="button"
              onClick={() => setIsDismissed(true)}
              className="absolute top-4 right-4 p-2 rounded-full bg-slate-100 hover:bg-slate-200 dark:bg-slate-800 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 border border-slate-300 dark:border-slate-700 shadow-md z-30 cursor-pointer hover:scale-105 transition-all"
              title="Close advertisement"
            >
              <X className="w-4 h-4 stroke-[2.5]" />
            </button>
          )}
          {renderContent()}
        </div>
      </div>
    );
  }

  // 3. STANDARD INLINE FORMAT
  return (
    <div
      className={`relative my-3 p-2.5 rounded-xl border border-slate-200/80 dark:border-slate-800 bg-white/70 dark:bg-slate-900/70 backdrop-blur-sm shadow-xs text-center overflow-hidden transition-all duration-200 ${className}`}
    >
      {renderContent()}
    </div>
  );
}
