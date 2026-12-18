# From group coursework to an offline Android demo

The December 2021 group report, January 2022 individual report and Android Studio source describe **For Foodies By Foodies**. They document a shared restaurant guide, street food listings, ratings and a discussion forum.

The original files remain separate. This edition uses a different Android application ID and a fresh source tree. It preserves the coursework’s subject and the choice between restaurants, street food and the forum. It is a Java rewrite of the user-facing demo. It does not include the original Git history.

## What changed

| Coursework feature | Offline behaviour |
| --- | --- |
| Restaurant and street food lists | The two models share a venue type with a category, area, price, description and ratings. Eight fictional entries ship with the app. |
| Reviews | Each venue starts with two fixture ratings. A guest can add one rating and replace it. The display rounds to one decimal place. The filter uses the unrounded mean. |
| Forum | Three discussions are available initially. Guests can add two more from a fixed set and choose one or more distinct replies per topic. |
| User profiles and privileged actions | One anonymous guest uses the demo. Registration, recovery, account management and administration have been removed. |
| Remote storage and media | Images are packaged locally. Session state lives in memory and survives a configuration change. Reset or process termination clears edits. |
| External services | The app has no runtime libraries, service configuration, web views, external booking links, analytics or remote database. |

## Source material

The [Foodie mark](images/foodie.svg) combines a fork, a piece of fruit and a map marker. The header and Android launcher use native vector resources. Two new images illustrate fictional menu items from the offline edition. [Roast squash with pearl barley](../app/src/main/res/drawable-nodpi/roast_squash.webp) represents Juniper Table. [Grilled skewers with lime](../app/src/main/res/drawable-nodpi/grilled_skewers.webp) represent Little Fire Cart. Each image serves as the cover for its whole category.

The original reports, design files, personal identifiers, screenshots, account details and development machine settings are excluded. The [new screenshots](../README.md#app-screens) use fictional data on an isolated emulator.

## Verification

The local build used JDK 17, Gradle 8.0, Android Gradle Plugin 8.0.0 and SDK Platform 33. JUnit is used only for tests. With dependencies cached, the build and tests also ran using Gradle’s offline mode.

| Check on Android 12, API 31 | Expected result |
| --- | --- |
| Filter the initial restaurant list | Juniper Table and Copper Ladle remain visible. |
| Give Juniper Table five stars, then edit to three | The average moves from 4.5 to 4.7 and then 4.0. The rating count stays at three. |
| Open Little Fire Cart | The street food details and review action appear. |
| Start a dessert topic and pick a reply | The reply appears in that discussion. |
| Confirm reset | Guest ratings, topics and replies disappear. Original fixtures return. |

The [manifest](../app/src/main/AndroidManifest.xml) declares a single launcher activity. The [offline check](../tools/check_offline.py) checks selected source constraints and uses Android’s packaged manifest inspection tool to verify the requested permissions. These checks cover this build only. The original repository, historical accounts and remote services remain outside this demo.
