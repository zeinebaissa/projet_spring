import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

/** Connexion email / mot de passe via Spring Boot (POST /api/auth/signin). */
@Component({standalone:true,imports:[RouterLink,FormsModule],templateUrl:'./login.component.html',styleUrl:'./login.component.css'})
export class LoginComponent implements OnInit {
  email='';
  motDePasse='';
  error='';
  loading=false;

  constructor(private auth:AuthService,private router:Router,private route:ActivatedRoute){}

  ngOnInit(){
    if(this.auth.isLoggedIn()) this.router.navigateByUrl(this.auth.dashboardLink());
  }

  async login(){
    this.error='';
    this.loading=true;
    try{
      await this.auth.signin(this.email,this.motDePasse);
      const returnUrl=this.route.snapshot.queryParamMap.get('returnUrl');
      this.router.navigateByUrl(returnUrl && returnUrl!=='/dashboard' ? returnUrl : this.auth.dashboardLink());
    }catch(e:any){
      this.error=e?.message ?? 'Connexion impossible';
    }finally{
      this.loading=false;
    }
  }
}
