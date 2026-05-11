#configuration example for basic table in single region dynamodb

name                            = "offlineRes"
hash_key                        = "pk"
range_key                       = "sk"
server_side_encryption_enabled  = true         // by default AWS managed key will be used. At Rest Encryption is always enabled by default.
point_in_time_recovery_enabled  = true
stream_enabled                  = true

attributes = [
  {
    name = "pk"
    type = "S"
  },
  {
    name = "sk"
    type = "S"
  }
]

replica_regions = [{ region_name = "us-west-1" }]

tags = {
   resource-name  = "offer-sync"
     application = "hrp"
     cost-center = "04813"
     pci = "false"
     bia-tier = "3"
     tag_name = "DynamoDB HRP application"
     tag_environment = "prd"
     tag_team = "csiMW"
     workgroup = "csiMW"
     group = "cost-center 04813"
     function = "database"
     cluster = "primaryuseast1"
     terraform = "Y"
     department = "csiMW"
     app-version = "1.0"
     project = "Modern WEBoffer migration"
}

#Provider non-pci_db_prod configuration
target_account_key = "387396275810"
primary_region = "us-east-1"
other_region = "us-west-1"
