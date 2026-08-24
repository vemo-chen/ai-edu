---
name: Happy Campus
colors:
  surface: '#fbfaee'
  surface-dim: '#dbdbcf'
  surface-bright: '#fbfaee'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f5f4e8'
  surface-container: '#efeee3'
  surface-container-high: '#e9e9dd'
  surface-container-highest: '#e4e3d7'
  on-surface: '#1b1c15'
  on-surface-variant: '#424752'
  inverse-surface: '#303129'
  inverse-on-surface: '#f2f1e5'
  outline: '#727783'
  outline-variant: '#c2c6d4'
  surface-tint: '#175db2'
  primary: '#004790'
  on-primary: '#ffffff'
  primary-container: '#1a5fb4'
  on-primary-container: '#cbdcff'
  inverse-primary: '#aac7ff'
  secondary: '#006780'
  on-secondary: '#ffffff'
  secondary-container: '#5ed8ff'
  on-secondary-container: '#005c72'
  tertiary: '#5c4400'
  on-tertiary: '#ffffff'
  tertiary-container: '#7a5b00'
  on-tertiary-container: '#ffd679'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d6e3ff'
  primary-fixed-dim: '#aac7ff'
  on-primary-fixed: '#001b3e'
  on-primary-fixed-variant: '#00458d'
  secondary-fixed: '#b7eaff'
  secondary-fixed-dim: '#5bd5fc'
  on-secondary-fixed: '#001f28'
  on-secondary-fixed-variant: '#004e61'
  tertiary-fixed: '#ffdf9b'
  tertiary-fixed-dim: '#edc157'
  on-tertiary-fixed: '#251a00'
  on-tertiary-fixed-variant: '#5b4300'
  background: '#fbfaee'
  on-background: '#1b1c15'
  surface-variant: '#e4e3d7'
typography:
  headline-xl:
    fontFamily: Plus Jakarta Sans
    fontSize: 48px
    fontWeight: '800'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 32px
    fontWeight: '800'
    lineHeight: 40px
    letterSpacing: -0.01em
  headline-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '800'
    lineHeight: 32px
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '500'
    lineHeight: 28px
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '500'
    lineHeight: 24px
  label-bold:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '700'
    lineHeight: 20px
rounded:
  sm: 0.5rem
  DEFAULT: 1rem
  md: 1.5rem
  lg: 2rem
  xl: 3rem
  full: 9999px
spacing:
  base: 8px
  xs: 4px
  sm: 12px
  md: 24px
  lg: 48px
  xl: 80px
  gutter: 24px
  margin: 32px
---

## Brand & Style

This design system is built around the "Happy Campus" narrative—a visual language that prioritizes warmth, safety, and encouragement for primary school students and educators. The brand personality is energetic yet nurturing, using a "Modern Cartoon" aesthetic that balances playful, organic shapes with high-clarity information architecture.

The style leverages a mix of **Soft Tactile** and **High-Contrast Bold** elements. Large, pill-shaped components and thick, friendly borders create a sense of physical toy-like objects that are satisfying to interact with. Whitespace is used generously but is always "warm" to ensure the interface never feels sterile or intimidating. The goal is to transform student evaluation from a stressful event into a celebratory milestone.

## Colors

The palette is derived directly from the campus mascot, ensuring a cohesive brand experience. 

- **Joyful Blue (#1a5fb4):** Used for primary actions, headers, and core brand moments. It provides the necessary professional weight for teachers while remaining vibrant.
- **Sunny Cyan (#4CC9F0):** Acts as a high-energy secondary color for progress bars, active states, and focus elements.
- **Playful Yellow (#FFD166):** Reserved for highlights, celebratory badges, and "Aha!" moments.
- **Warm Backgrounds:** Instead of pure white, we use a creamy off-white (#FDFCF0) to reduce eye strain and increase the "cozy" factor of the digital environment.

All colors must meet WCAG AA standards for contrast against the warm neutral background to ensure accessibility for all students.

## Typography

We use **Plus Jakarta Sans** for its incredibly friendly, open counters and rounded terminals that mirror the soft UI shapes. 

Typography is scaled aggressively to help younger readers focus on one task at a time. Headlines use the "ExtraBold" weight to create a clear hierarchy and an editorial, storybook feel. Body text remains at a minimum of 16px to ensure maximum legibility for developing readers. Character tracking is slightly tightened for headlines to give them a "chunky" and impactful appearance, while body text uses standard tracking for clarity.

## Layout & Spacing

This design system utilizes a **Fluid-Fixed Hybrid Grid**. Content is centered within a maximum width of 1280px on desktop to prevent lines of text from becoming too long, while margins expand fluidly.

The spacing rhythm is based on an 8px baseline. However, to maintain the "Happy Campus" feel, we favor "Oversized Spacing." Component padding is intentionally generous (minimum 24px) to make the UI feel breathable and easy to tap for smaller hands or less precise mouse movements. 

- **Mobile:** 4-column grid, 16px margins.
- **Tablet:** 8-column grid, 24px margins.
- **Desktop:** 12-column grid, 32px margins with fixed gutters of 24px.

## Elevation & Depth

We avoid complex shadows and standard "floating" elevation. Instead, we use **Tonal Stacking** and **Soft Insets**.

1.  **Level 0 (Background):** Warm neutral base (#FDFCF0).
2.  **Level 1 (Cards):** Pure white surfaces with a thick, low-opacity border (2px stroke of Primary Blue at 10% opacity).
3.  **Level 2 (Interactive):** Elements use a "Soft Plump" effect—a subtle bottom shadow (4px blur, 10% opacity) that makes buttons look like they are sitting on the surface, ready to be pressed.

When an element is hovered or active, it should "squish" (scale slightly) rather than lift, reinforcing the tactile, physical nature of the UI.

## Shapes

The shape language is defined by the **Pill-Shaped** (3) roundedness level. There are no sharp corners in this design system. 

- **Standard Buttons & Inputs:** Full pill radius (height / 2).
- **Cards & Modals:** 24px to 32px corner radius.
- **Selection Indicators:** Circular or fully rounded capsules.

This extreme roundness minimizes visual "tension" and ensures the application feels safe and inviting. Icons must follow this rule, using rounded caps and joins exclusively.

## Components

### Buttons
Buttons are chunky and colorful. Primary buttons use 'Joyful Blue' with white text. They feature a 2px darker bottom border to create a "3D pressed" effect. All buttons must have a minimum height of 48px to accommodate touch and motor-skill variability.

### Cards
Cards are the primary container for student data. They use a 24px corner radius and a 2px soft border. Headings within cards are always paired with a friendly icon to help non-readers or early readers navigate by visual cues.

### Progress & Evaluation
Progress bars are thick (12px minimum) and use 'Sunny Cyan' for the fill. "Stars" or "Badges" are used for evaluation instead of just numerical grades, utilizing 'Playful Yellow' to symbolize achievement.

### Inputs & Forms
Input fields are "Sunken Capsules." They use the same full-roundedness as buttons but with a light-colored fill and a subtle inner shadow to indicate they are "wells" for information.

### Icons
Icons should be "chunky" (2px stroke minimum) and use rounded terminals. They should never be purely decorative; every icon should serve as a landmark for navigation.