bucket = "cf-apps-terraform-state"
key    = "my_org/non_pci/middleware/prod/offline-res/dynamodb/offline-res-prod-table/terraform.tfstate"
region = "us-east-1"

# key formant 
# my_org/[pci/non-pci/]/[tower]/[env]/[sub-env]/[app-name]/[aws-service]/[table-name]/terraform.tfstate