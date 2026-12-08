# Precedence: repo documents vs skills

Decision from the user (2026-11-23): **where a skill and a repo document are
redundant, the skill wins.** The rule below makes that precise, because a blanket
"skills win" would let a Tailwind skill overrule a Compose app.

## Order of authority

1. **Repo facts always win over a skill.** Symbol names, file paths, build commands,
   engine parameters, persisted keys, user rules — a skill knows none of this.
   `AGENTS.md` is authoritative for those.
2. **On redundancy, the skill wins.** If a skill and a design document cover the same
   topic at the same level (tokens, spacing, states, accessibility, colour choice,
   component API shape), follow the skill: it is more detailed, sourced and dated.
3. **Scope guard.** A skill only wins inside its own stack. `ui-styling`
   (shadcn/Tailwind) and `design` (marketing collateral) never overrule
   `DesignKit.md` for this Compose app. `ui-ux-pro-max --stack jetpack-compose`,
   `compose-*`, `design-system` and `accessibility-engineering` do.
4. **The process rules stay untouched.** `DESIGN_AGENT.md` (golden rules R1-R8,
   measure-don't-assert, anti-loop protocol) and `AGENT_DESIGNER.md` (HTML → Kotlin
   fidelity audit) have no equivalent in any skill. No skill overrides them.

## Redundancy map (measured 2026-11-23)

| Topic | Repo document | Skill | Winner |
|---|---|---|---|
| Token architecture | `DesignKit.md` §2 (1 flat section) | `design-system` (primitive → semantic → component, 7 refs) | **skill** |
| Accessibility | `DesignKit.md` §19 | `accessibility-engineering` (WCAG 2.2 AA audit + remediation) | **skill** |
| Colour / typography choice | `DesignKit.md` §7 | `ui-ux-pro-max` (194 palettes, 74 pairings, 141 UX rules) | **skill** |
| Visual languages | `DesignKit.md` §3 (12 directions) | `ui-ux-pro-max` (80 styles) | **skill** on breadth, **DesignKit** on render cost |
| Component API shape | `DesignKit.md` §5, §9-15 | `compose-component-design`, `compose-visuals-footguns` (37 traps) | **skill** |
| Compose rendering cost, glass, blur, 3D, shaders | `DesignKit.md` §5-8, §21 | — (no skill covers it) | **DesignKit** |
| DesignKit catalogue `M001..M228` | `AGENTS/kits/DesignKit/INDEX.md` | — | **DesignKit** |
| Process, golden rules, anti-loop | `DESIGN_AGENT.md` R1-R8 | — | **repo** |
| HTML/JSX → Kotlin fidelity | `AGENT_DESIGNER.md` phases 1-6 | — | **repo** |
| Build, symbols, persistence, user rules | `AGENTS.md` | — | **repo** |

## Practical consequence

Read `DESIGN_AGENT.md` first (mandatory), then the matching skill for the *content*
question, then `DesignKit.md` for the *Android implementation*. When the skill and
`DesignKit.md` disagree on a value, the skill wins; when they disagree on what
Compose API to call, `DesignKit.md` wins.
