---
name: ChocApp Design System
colors:
  surface: '#f8f9fa'
  surface-dim: '#d9dadb'
  surface-bright: '#f8f9fa'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f4f5'
  surface-container: '#edeeef'
  surface-container-high: '#e7e8e9'
  surface-container-highest: '#e1e3e4'
  on-surface: '#191c1d'
  on-surface-variant: '#5c403c'
  inverse-surface: '#2e3132'
  inverse-on-surface: '#f0f1f2'
  outline: '#916f6b'
  outline-variant: '#e6bdb8'
  surface-tint: '#bf0811'
  primary: '#bb020f'
  on-primary: '#ffffff'
  primary-container: '#e02a25'
  on-primary-container: '#fffbff'
  inverse-primary: '#ffb4aa'
  secondary: '#5d5c74'
  on-secondary: '#ffffff'
  secondary-container: '#e2e0fc'
  on-secondary-container: '#63627a'
  tertiary: '#805200'
  on-tertiary: '#ffffff'
  tertiary-container: '#a16900'
  on-tertiary-container: '#fffbff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffdad5'
  primary-fixed-dim: '#ffb4aa'
  on-primary-fixed: '#410001'
  on-primary-fixed-variant: '#930008'
  secondary-fixed: '#e2e0fc'
  secondary-fixed-dim: '#c6c4df'
  on-secondary-fixed: '#1a1a2e'
  on-secondary-fixed-variant: '#45455b'
  tertiary-fixed: '#ffddb4'
  tertiary-fixed-dim: '#ffb955'
  on-tertiary-fixed: '#291800'
  on-tertiary-fixed-variant: '#633f00'
  background: '#f8f9fa'
  on-background: '#191c1d'
  surface-variant: '#e1e3e4'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.02em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 4px
  gutter: 16px
  margin-mobile: 20px
  tap-target-min: 56px
  container-padding: 16px
---

## Brand & Style
The design system is engineered for high-stress environments where clarity, speed, and reliability are paramount. Designed for the Colombian automotive market, it balances the urgency of emergency response with the professional rigor of legal and insurance documentation.

The aesthetic follows a **Corporate Modern** approach with a focus on functional minimalism. It prioritizes high-contrast interactions and a "utility-first" hierarchy to ensure drivers can navigate the interface even under duress. Visual elements are clean and flat, using subtle shadows only to provide necessary depth and touch cues without adding cognitive load.

## Colors
The palette is rooted in safety and institutional trust.
- **Primary (Emergency Red):** Used for critical actions, SOS triggers, and high-priority alerts.
- **Secondary (Dark Navy):** Provides a grounded, professional foundation for navigation and secondary actions.
- **Accent (Alert Amber):** Reserved for warnings, pending states, and informational callouts that require attention but not immediate panic.
- **Success (Safety Green):** Used for completed steps, valid documentation, and positive confirmations.
- **Background:** A soft off-white to reduce glare and improve legibility of dark text elements.

## Typography
The design system utilizes **Inter** exclusively for its exceptional legibility on mobile screens and neutral, modern tone. 

- **Headlines:** Use Bold (700) or SemiBold (600) weights to establish clear hierarchy. Display sizes are used for emergency triggers.
- **Body:** Regular (400) weight is used for all descriptive text and form labels to ensure maximum readability during data entry.
- **Labels:** SemiBold (600) is used for status badges and buttons to maintain visual weight against high-contrast backgrounds.

## Layout & Spacing
This design system employs an **8px linear scale** for consistent spacing and alignment.

- **Mobile Grid:** A fluid grid with 20px outer margins and 16px gutters.
- **Tap Targets:** In emergency contexts, all interactive elements (buttons, list items) must adhere to a minimum height of **56px** to accommodate shaky hands or rapid interaction.
- **Grouping:** Use 16px spacing between related form elements and 24px-32px between distinct content sections.

## Elevation & Depth
Depth is conveyed through **soft ambient shadows** rather than heavy borders or skeuomorphism.
- **Surface Level (0dp):** The main background #F8F9FA.
- **Card Level (2dp):** White surfaces (#FFFFFF) with a soft shadow (8% opacity Black, 12px blur, 4px Y-offset) are used to group documentation data.
- **Active States:** Subtle 1px inner strokes in the primary or secondary color are used to indicate focus in form fields, rather than increasing shadow depth.

## Shapes
Shape language is used to categorize the "feel" of UI elements:
- **Buttons:** 8px radius for a structured, dependable appearance.
- **Cards & Inputs:** 12px radius to soften the interface and differentiate content containers from action items.
- **Pills & Badges:** 20px (full-round) radius for status indicators (VIGENTE, etc.) to distinguish them from interactive buttons.

## Components
- **Buttons:** Primary buttons use a solid #E8302A fill with White text. Secondary buttons use a #1A1A2E fill or outline. All main mobile buttons have a minimum height of 56px.
- **Status Badges:** 
    - **VIGENTE:** #27AE60 background (10-15% opacity) with solid green text.
    - **VENCE PRONTO:** #F5A623 background (10-15% opacity) with solid amber text.
    - **VENCIDO:** #E8302A background (10-15% opacity) with solid red text.
- **Input Fields:** Large tap areas (56px height) with 12px rounded corners. Outlined style with 1px #D1D5DB borders, moving to 2px #1A1A2E on focus.
- **Cards:** Used for vehicle info and accident reports. 12px radius, white fill, soft shadow.
- **Icons:** Outlined style (2px stroke) from the Lucide or Phosphor library. Ensure icons are consistently sized at 24px within their containers.
- **Emergency Action:** A dedicated floating or prominent fixed button for "Reportar Accidente," using the Primary Red and high-contrast typography.