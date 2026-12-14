import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

/**
 * Inscription via Spring Boot (POST /api/auth/signup). Un compte créé ici est un compte Donneur.
 * Les comptes Hôpital / Centre de don / Administrateur sont créés par l'administrateur.
 */
@Component({standalone:true,imports:[RouterLink,FormsModule],templateUrl:'./signup.component.html',styleUrl:'./signup.component.css'})
export class SignupComponent {
  nom='';
  email='';
  motDePasse='';
  error='';
  loading=false;

  constructor(public auth:AuthService,private router:Router){}

  async register(){
    this.error='';
    this.loading=true;
    try{
      await this.auth.signup(this.nom,this.email,this.motDePasse);
      this.router.navigateByUrl(this.auth.dashboardLink());
    }catch(e:any){
      this.error=e?.message ?? 'Inscription impossible';
    }finally{
      this.loading=false;
    }
  }
}
