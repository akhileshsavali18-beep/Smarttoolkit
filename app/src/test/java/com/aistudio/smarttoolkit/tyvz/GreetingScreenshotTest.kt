package com.aistudio.smarttoolkit.tyvz

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.aistudio.smarttoolkit.tyvz.ui.theme.MyApplicationTheme
import com.aistudio.smarttoolkit.tyvz.billing.Membership
import com.aistudio.smarttoolkit.tyvz.billing.MemberState
import com.aistudio.smarttoolkit.tyvz.billing.REVIEW_PROVIDER
import com.aistudio.smarttoolkit.tyvz.ui.components.MembershipDetails
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class ReviewerMembershipScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun reviewer_membership_screenshot() {
    composeTestRule.setContent { MyApplicationTheme { MembershipDetails(Membership(state = MemberState.ACTIVE, provider = REVIEW_PROVIDER)) {} } }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/reviewer_membership.png")
  }
}
