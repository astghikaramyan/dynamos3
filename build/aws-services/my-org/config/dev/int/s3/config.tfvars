is_encryption_enabled = true
bucket_name = "offlineres-int"

lifecycle_rules = [
  {
    id              = "ExpireObjectsofferSYNC"
    prefix          = "offer-sync/"
    enabled         = true
    expiration_days = 1825
  }
]

#Provider configuration
target_account_key = "811307098632"
primary_region = "us-east-1"