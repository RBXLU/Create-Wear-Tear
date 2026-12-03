# Sudden Failures

Parts don't only break when their wear runs out. Now and then a running part gives way on its own. You get a few seconds of warning, and if you react in time, you can save it.

## How likely

A brand-new part running at 64 RPM fails on average once every **100 hours** of running (`hoursBetweenFailures`). With a big factory that still adds up: a hundred running parts give you about one failure an hour.

The chance goes up with:

| Factor | Effect |
|---|---|
| Wear | ×(1 + 20 × wear²): ×2.8 at 30%, ×9.5 at 65%, ×15 at 85% |
| Speed | ×(speed / 64)^0.75, same as normal wear |
| Misuse | the same multipliers as on the [Misuse](Misuse.md) page: overspeed, gear ratio, overload, water |
| Hardening | ×0.35 for coated parts |

So a badly worn cogwheel that overspeeds in an overloaded network is far more likely to fail than a fresh, hardened one at a comfortable speed. Parts that stand still never fail.

## The warning

When a part starts to fail, it **creaks and smokes** for 6 seconds (`warningSeconds`), about once a second. Looking at it shows **Part Failing** even without goggles. Through goggles you see a countdown:

> ⚠ About to fail! 4 s

![A failing part with its countdown](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/12_goggles_failing.png)

## Saving the part

**Stop the part before the countdown runs out.** Anything that brings its speed to zero works: powering a clutch with a lever, or breaking a shaft between the part and its source. Don't flip a gearshift instead: reversing a running line is a [jolt](Misuse.md#jolts) and does not stop it.

The part settles with a dull knock and a puff of steam. It survives with 5% extra wear (`avertedWear`). Start the line again whenever you like.

A good habit for important lines: put a clutch with a lever near the motor, so one click stops everything.

## If you are too late

The part breaks with a bang and a burst of sparks, just as if its wear had run out (see [Breakdowns](Breakdowns.md)). The shock also runs into everything it was coupled to: each connected neighbour takes 3% wear (`cascadeWear`), or 1.5% if it is hardened. A worn neighbour may cross into the next stage and lose teeth too.

## Turning it off or down

In `config/create_wear-server.toml`:

```toml
[sudden]
    enabled = true
    hoursBetweenFailures = 100.0
    warningSeconds = 6
    avertedWear = 0.05
    cascadeWear = 0.03
```

- `enabled = false` turns sudden failures off. Parts then only break when their wear runs out.
- A larger `hoursBetweenFailures` makes them rarer.
- `warningSeconds = 0` removes the warning: parts snap without notice.

Admins can trigger a failure on purpose with `/createwear fail <pos>`, see [Commands](Commands.md).
