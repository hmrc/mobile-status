/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.mobilestatus.domain.types

import org.scalatestplus.play.PlaySpec
import play.api.libs.json.{JsError, JsNull, JsSuccess, JsValue, Json}
import uk.gov.hmrc.mobilestatus.domain.{FeatureFlag, StatusResponse, Urls}

class StatusResponseSpec extends PlaySpec {

  "StatusResponse" should {

    "serialize to JSON correctly" in {
      val statusResponse = StatusResponse(
        feature = List.empty,
        urls = Urls(manageGovGatewayIdUrl = "someUrl1,", helpDAUrl = "someUrl2"),
        appAuthThrottle = 5,
        fullScreenInfoMessage = None
      )

      val json = Json.toJson(statusResponse)

      (json \ "feature").as[List[FeatureFlag]] mustBe empty
      (json \ "appAuthThrottle").as[Int] mustBe 5
      (json \ "fullScreenInfoMessage").asOpt[JsValue] mustBe None
    }

    "deserialize JSON without optional fullScreenInfoMessage" in {
      val json = Json.obj(
        "feature" -> Json.arr(),
        "urls" -> Json.obj(
          "manageGovGatewayIdUrl" -> "someUrl1",
          "helpDAUrl" -> "soneUrl2"
        ),
        "appAuthThrottle" -> 5
      )

      val result = json.validate[StatusResponse]

      result mustBe a[JsSuccess[_]]

      result.get.fullScreenInfoMessage mustBe None
      result.get.appAuthThrottle mustBe 5
    }

    "deserialize JSON with fullScreenInfoMessage" in {
      val messageJson = Json.obj(
          "id" -> "1",
          "type" -> "testContent",
          "content" -> Json.obj(
            "title" -> "shuttering for today",
            "body"  -> "shuttering for today"
          )
      )

      val json = Json.obj(
        "feature" -> Json.arr(),
        "urls" -> Json.obj(
          "manageGovGatewayIdUrl" -> "someUrl1",
          "helpDAUrl" -> "soneUrl2"
        ),
        "appAuthThrottle" -> 5,
        "fullScreenInfoMessage" -> messageJson
      )

      val result = json.validate[StatusResponse]

      result mustBe a[JsSuccess[_]]
      result.get.fullScreenInfoMessage mustBe defined
    }

    "serialize optional fullScreenInfoMessage as JSON null when None" in {
      val json = Json.obj(
        "feature" -> Json.arr(),
        "urls" -> Json.obj(
          "manageGovGatewayIdUrl" -> "someUrl1",
          "helpDAUrl" -> "soneUrl2"
        ),
        "appAuthThrottle" -> 5,
        "fullScreenInfoMessage" -> JsNull
      )

      val result = json.validate[StatusResponse]

      result.get.fullScreenInfoMessage mustBe None
    }

    "fail deserialization when required fields are missing" in {
      val json = Json.obj(
        "feature" -> Json.arr()
      )

      val result = json.validate[StatusResponse]

      result mustBe a[JsError]
    }

    "fail deserialization when appAuthThrottle has an invalid type" in {
      val json = Json.obj(
        "feature" -> Json.arr(),
        "urls" -> Json.obj(),
        "appAuthThrottle" -> "invalid"
      )

      val result = json.validate[StatusResponse]

      result mustBe a[JsError]
    }
  }
}
