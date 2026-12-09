package com.govi.androidbedrock.feature.demo.presentation.sdui

data class DemoSduiPreset(
    val id: String,
    val title: String,
    val json: String,
)

object DemoSduiPresets {
    val all: List<DemoSduiPreset> =
        listOf(
            DemoSduiPreset(
                id = "fintech-promo",
                title = "Fintech & Plugin",
                json =
                    """
                    {
                      "schemaVersion": 1,
                      "screenId": "promo_dashboard",
                      "initialState": {
                        "tier": "Gold",
                        "cashback": "5.0%"
                      },
                      "root": {
                        "type": "column",
                        "spacing": "Medium",
                        "children": [
                          {
                            "type": "card",
                            "variant": "Elevated",
                            "children": [
                              {
                                "type": "row",
                                "children": [
                                  { "type": "text", "text": "Dynamic Rewards ({tier})", "style": "TitleMedium" },
                                  { "type": "badge", "text": "Server JSON", "variant": "Info" }
                                ]
                              },
                              {
                                "type": "text",
                                "text": "Custom feature plugin widget rendered via Hilt @IntoSet below:",
                                "style": "BodySmall",
                                "tone": "Muted"
                              },
                              {
                                "type": "metric_tile",
                                "label": "Active Cashback Rate",
                                "value": "{cashback} Instant",
                                "badge": "Plugin Widget",
                                "badgeVariant": "Success"
                              },
                              {
                                "type": "button",
                                "text": "Claim & Jump to MVI Demo",
                                "variant": "Primary",
                                "action": {
                                  "type": "batch",
                                  "actions": [
                                    { "type": "track_analytics", "eventName": "sdui_promo_claimed", "params": { "tier": "{tier}" } },
                                    { "type": "navigate", "target": "demo_detail", "args": { "optionId": "mvi-architecture" } }
                                  ]
                                }
                              }
                            ]
                          }
                        ]
                      }
                    }
                    """.trimIndent(),
            ),
            DemoSduiPreset(
                id = "dynamic-form",
                title = "Conditional Form",
                json =
                    """
                    {
                      "schemaVersion": 1,
                      "screenId": "onboarding_kyc",
                      "initialState": {
                        "full_name": "",
                        "accepted_terms": "false",
                        "submitted": "false"
                      },
                      "root": {
                        "type": "card",
                        "variant": "Outlined",
                        "children": [
                          { "type": "text", "text": "Zero-Code Onboarding Form", "style": "TitleMedium" },
                          {
                            "type": "input",
                            "stateKey": "full_name",
                            "label": "Full Name",
                            "placeholder": "Type at least 3 chars",
                            "isRequired": true,
                            "minLength": 3
                          },
                          {
                            "type": "toggle",
                            "stateKey": "accepted_terms",
                            "label": "Accept dynamic terms & conditions"
                          },
                          {
                            "type": "button",
                            "text": "Submit Profile",
                            "variant": "Primary",
                            "enabledWhen": { "stateKey": "accepted_terms", "equals": "true" },
                            "action": {
                              "type": "batch",
                              "actions": [
                                { "type": "set_state", "key": "submitted", "value": "true" },
                                { "type": "track_analytics", "eventName": "sdui_form_submitted", "params": { "user": "{full_name}" } },
                                { "type": "show_message", "message": "Welcome, {full_name}! SDUI form submitted." }
                              ]
                            }
                          },
                          {
                            "type": "badge",
                            "text": "Submitted for {full_name}",
                            "variant": "Success",
                            "visibleWhen": { "stateKey": "submitted", "equals": "true" }
                          }
                        ]
                      }
                    }
                    """.trimIndent(),
            ),
            DemoSduiPreset(
                id = "unknown-fallback",
                title = "Version Safety",
                json =
                    """
                    {
                      "schemaVersion": 2,
                      "screenId": "future_client_test",
                      "root": {
                        "type": "card",
                        "variant": "Filled",
                        "children": [
                          { "type": "text", "text": "Forward-Compatibility Test", "style": "TitleMedium" },
                          {
                            "type": "text",
                            "text": "Payload below includes an unrecognized v9 widget and unknown action. Old clients never crash.",
                            "style": "BodySmall",
                            "tone": "Muted"
                          },
                          { "type": "future_ai_carousel_v9", "experimentalFlag": true },
                          {
                            "type": "button",
                            "text": "Trigger Unknown Action Safely",
                            "variant": "Outlined",
                            "action": { "type": "future_biometric_action" }
                          }
                        ]
                      }
                    }
                    """.trimIndent(),
            ),
        )
}
