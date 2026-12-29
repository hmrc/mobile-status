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
import play.api.libs.json.{JsSuccess, Json}
import uk.gov.hmrc.mobilestatus.domain.{Content, FullScreenInfoMessage}

class FullScreenInfoMessageSpec extends PlaySpec{

  "FullScreenInfoMessage" should {
    "serialize FullScreenInfoMessage to json correctly" in {
      val fullScreenInfo = FullScreenInfoMessage(
        id = "1",
        `type` = "test",
        content = Content(title = "test1", body = Some("test2"))
      )

      val json = Json.toJson(fullScreenInfo)
      (json \ "id").as[String] mustBe "1"
      (json \ "type").as[String] mustBe "test"
      (json \ "content" \ "title").as[String] mustBe "test1"
      (json \ "content" \ "body").as[String] mustBe "test2"

    }

    "deserialize FullScreenInfoMessage from JSON correctly" in {
      val json = Json.obj(
        "id" -> "1",
        "type" -> "test",
        "content" -> Json.obj(
          "title" -> "test1",
          "body" -> "test2"
        )
      )

      val result = json.validate[FullScreenInfoMessage]

      result mustBe a[JsSuccess[_]]

      result.get.id mustBe "1"
      result.get.`type` mustBe "test"
      result.get.content.title mustBe "test1"
      result.get.content.body mustBe Some("test2")
    }
  }

}
