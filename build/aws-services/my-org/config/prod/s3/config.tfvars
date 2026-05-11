is_encryption_enabled = true
bucket_name = "offlineres-prod"

lifecycle_rules = [
  {
    id              = "ExpireObjectsofferSYNC"
    prefix          = "offer-sync/"
    enabled         = true
    expiration_days = 1825
  }
]


#Provider configuration
target_account_key = "387396275810"
primary_region = "us-east-1"